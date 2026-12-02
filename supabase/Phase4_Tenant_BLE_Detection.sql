-- RentConnect Phase 4.1: secure tenant BLE detection reporting
-- Requires the Phase 3 device-enrollment migration (device_instance_id, consent fields)
-- and the existing Phase 1 presence_logs schema.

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

    -- Only the authenticated tenant's currently enrolled, consented, non-revoked
    -- installation can submit detections for this house.
    select rd.id
      into v_device_id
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
        raise exception 'This phone is not actively enrolled for this boarding house.'
            using errcode = '42501';
    end if;

    if not exists (
        select 1
          from public.tenant_assignments ta
          join public.rooms r on r.id = ta.room_id
         where ta.tenant_id = v_tenant_id
           and ta.end_date is null
           and r.house_id = p_house_id
           and r.is_active = true
    ) then
        raise exception 'No active room assignment exists for this boarding house.'
            using errcode = '42501';
    end if;

    insert into public.presence_logs (
        house_id, tenant_id, device_id, beacon_id, detected_at, rssi
    ) values (
        p_house_id, v_tenant_id, v_device_id, trim(p_beacon_id), v_detected_at,
        greatest(-127, least(20, coalesce(p_rssi, -127)))
    );

    return v_detected_at;
end;
$$;

revoke all on function public.report_tenant_presence_detection(uuid, uuid, text, integer) from public;
revoke all on function public.report_tenant_presence_detection(uuid, uuid, text, integer) from anon;
grant execute on function public.report_tenant_presence_detection(uuid, uuid, text, integer) to authenticated;
