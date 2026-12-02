-- RentConnect Phase 4.2: automatic tenant BLE monitoring and server-derived presence.
-- Run after Phase 3 device enrollment and Phase 4.1 detection migrations.
-- Presence is based on recent beacon detections; it is NOT proof of physical occupancy.

alter table public.registered_devices
  add column if not exists monitoring_status text not null default 'not_started',
  add column if not exists bluetooth_enabled boolean,
  add column if not exists monitoring_status_updated_at timestamptz not null default now();

alter table public.registered_devices
  drop constraint if exists registered_devices_monitoring_status_check;
alter table public.registered_devices
  add constraint registered_devices_monitoring_status_check
  check (monitoring_status in ('not_started','monitoring','stopped','bluetooth_off','permission_lost'));

create index if not exists registered_devices_presence_lookup_idx
  on public.registered_devices (house_id, user_id, created_at desc)
  where revoked_at is null;

-- A tenant may update only the status of their own active enrolled installation.
create or replace function public.set_tenant_presence_monitoring_state(
  p_device_instance_id uuid,
  p_status text,
  p_bluetooth_enabled boolean default null
)
returns timestamptz
language plpgsql
security definer
set search_path = public, pg_temp
as $$
declare
  v_now timestamptz := now();
begin
  if auth.uid() is null then
    raise exception 'Authentication is required.' using errcode = '42501';
  end if;
  if p_status not in ('monitoring','stopped','bluetooth_off','permission_lost') then
    raise exception 'Invalid monitoring status.' using errcode = '22023';
  end if;

  update public.registered_devices rd
     set monitoring_status = p_status,
         bluetooth_enabled = p_bluetooth_enabled,
         monitoring_status_updated_at = v_now
   where rd.user_id = auth.uid()
     and rd.device_instance_id = p_device_instance_id
     and rd.revoked_at is null
     and exists (
       select 1
         from public.tenant_assignments ta
         join public.rooms r on r.id = ta.room_id
        where ta.tenant_id = auth.uid()
          and ta.end_date is null
          and r.house_id = rd.house_id
          and r.is_active = true
     );

  if not found then
    raise exception 'No active enrolled device or room assignment was found.' using errcode = '42501';
  end if;
  return v_now;
end;
$$;

revoke all on function public.set_tenant_presence_monitoring_state(uuid,text,boolean) from public;
revoke all on function public.set_tenant_presence_monitoring_state(uuid,text,boolean) from anon;
grant execute on function public.set_tenant_presence_monitoring_state(uuid,text,boolean) to authenticated;

-- Replace the Phase 4.1 detection RPC so each successful detection refreshes
-- both the event log and the registered device's monitoring state.
create or replace function public.report_tenant_presence_detection(
    p_house_id uuid,
    p_device_instance_id uuid,
    p_beacon_id text,
    p_rssi integer
)
returns timestamptz
language plpgsql
security definer
set search_path = public, pg_temp
as $$
declare
    v_tenant_id uuid := auth.uid();
    v_device_id uuid;
    v_detected_at timestamptz := now();
begin
    if v_tenant_id is null then
        raise exception 'Authentication is required.' using errcode = '42501';
    end if;
    if p_house_id is null or p_device_instance_id is null then
        raise exception 'House and registered device identifiers are required.' using errcode = '22023';
    end if;
    if p_beacon_id is null or length(trim(p_beacon_id)) = 0 or length(p_beacon_id) > 100 then
        raise exception 'Invalid beacon identifier.' using errcode = '22023';
    end if;

    select rd.id into v_device_id
      from public.registered_devices rd
     where rd.user_id = v_tenant_id
       and rd.house_id = p_house_id
       and rd.device_instance_id = p_device_instance_id
       and rd.consent_given_at is not null
       and rd.consent_version is not null
       and rd.revoked_at is null
     order by rd.created_at desc
     limit 1;

    if v_device_id is null then
        raise exception 'This phone is not actively enrolled for this boarding house.' using errcode = '42501';
    end if;
    if not exists (
        select 1 from public.tenant_assignments ta
        join public.rooms r on r.id = ta.room_id
        where ta.tenant_id = v_tenant_id and ta.end_date is null
          and r.house_id = p_house_id and r.is_active = true
    ) then
        raise exception 'No active room assignment exists for this boarding house.' using errcode = '42501';
    end if;

    update public.registered_devices
       set monitoring_status = 'monitoring',
           bluetooth_enabled = true,
           monitoring_status_updated_at = v_detected_at
     where id = v_device_id;

    insert into public.presence_logs (house_id, tenant_id, device_id, beacon_id, detected_at, rssi)
    values (p_house_id, v_tenant_id, v_device_id, trim(p_beacon_id), v_detected_at,
            greatest(-127, least(20, coalesce(p_rssi, -127))));
    return v_detected_at;
end;
$$;

revoke all on function public.report_tenant_presence_detection(uuid, uuid, text, integer) from public;
revoke all on function public.report_tenant_presence_detection(uuid, uuid, text, integer) from anon;
grant execute on function public.report_tenant_presence_detection(uuid, uuid, text, integer) to authenticated;

-- Server computes effective status on every dashboard read. No client-side clock
-- or scheduled job is needed for the 3-minute stale transition. Drop the prior
-- overload first because PostgreSQL cannot change a function return table in place.
drop function if exists public.get_landlord_tenant_presence(uuid);

create or replace function public.get_landlord_tenant_presence(p_house_id uuid)
returns table (
  tenant_id uuid,
  tenant_name text,
  room_id uuid,
  room_number text,
  monitoring_enabled boolean,
  last_detected_at timestamptz,
  monitoring_status text,
  bluetooth_enabled boolean,
  effective_status text,
  status_updated_at timestamptz
)
language plpgsql
stable
security definer
set search_path = public, pg_temp
as $$
begin
  if auth.uid() is null or not public.is_house_landlord(p_house_id) then
    raise exception 'Only the house landlord can view tenant presence.' using errcode = '42501';
  end if;

  return query
  with active_tenants as (
    select distinct on (ta.tenant_id)
      ta.tenant_id, p.full_name, r.id as room_id, r.room_number
    from public.tenant_assignments ta
    join public.rooms r on r.id = ta.room_id
    join public.profiles p on p.id = ta.tenant_id
    where r.house_id = p_house_id and r.is_active = true
      and ta.end_date is null and p.is_active = true
    order by ta.tenant_id, ta.start_date desc, ta.created_at desc
  ), latest_device as (
    select distinct on (rd.user_id)
      rd.user_id, rd.monitoring_status, rd.bluetooth_enabled,
      rd.monitoring_status_updated_at, rd.id as device_id
    from public.registered_devices rd
    where rd.house_id = p_house_id and rd.revoked_at is null
    order by rd.user_id, rd.created_at desc
  ), latest_detection as (
    select distinct on (pl.tenant_id)
      pl.tenant_id, pl.detected_at
    from public.presence_logs pl
    where pl.house_id = p_house_id
    order by pl.tenant_id, pl.detected_at desc
  )
  select
    at.tenant_id,
    at.full_name,
    at.room_id,
    at.room_number,
    coalesce(ld.monitoring_status = 'monitoring', false),
    ldet.detected_at,
    coalesce(ld.monitoring_status, 'not_started'),
    ld.bluetooth_enabled,
    case
      when ld.device_id is null then 'not_enrolled'
      when ld.monitoring_status = 'stopped' then 'monitoring_stopped'
      when ld.monitoring_status = 'bluetooth_off' then 'bluetooth_off'
      when ld.monitoring_status = 'permission_lost' then 'monitoring_interrupted'
      when ldet.detected_at is null then 'awaiting_detection'
      when ldet.detected_at >= now() - interval '3 minutes' then 'present'
      else 'signal_lost'
    end,
    ld.monitoring_status_updated_at
  from active_tenants at
  left join latest_device ld on ld.user_id = at.tenant_id
  left join latest_detection ldet on ldet.tenant_id = at.tenant_id
  order by at.room_number, at.full_name;
end;
$$;

revoke all on function public.get_landlord_tenant_presence(uuid) from public;
revoke all on function public.get_landlord_tenant_presence(uuid) from anon;
grant execute on function public.get_landlord_tenant_presence(uuid) to authenticated;
