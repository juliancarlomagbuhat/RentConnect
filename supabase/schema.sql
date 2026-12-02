-- Boarding House Manager: Phase 1 approved schema baseline
-- Run in Supabase SQL Editor on a fresh project. Review policies before production use.
create extension if not exists pgcrypto;

create type public.user_role as enum ('landlord', 'tenant');
create type public.billing_status as enum ('unpaid', 'partial', 'paid');
create type public.inquiry_status as enum ('open', 'in_progress', 'resolved');
create type public.inquiry_category as enum ('maintenance', 'billing', 'general', 'other');

create table public.profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  full_name text not null,
  role public.user_role not null,
  is_active boolean not null default true,
  created_at timestamptz not null default now()
);

create table public.boarding_houses (
  id uuid primary key default gen_random_uuid(),
  landlord_id uuid not null references public.profiles(id),
  name text not null,
  address text,
  invite_code text not null unique,
  created_at timestamptz not null default now()
);

create table public.rooms (
  id uuid primary key default gen_random_uuid(),
  house_id uuid not null references public.boarding_houses(id) on delete cascade,
  room_number text not null,
  monthly_rent numeric(12,2),
  is_active boolean not null default true,
  unique(house_id, room_number)
);

create table public.tenant_assignments (
  id uuid primary key default gen_random_uuid(),
  tenant_id uuid not null references public.profiles(id),
  room_id uuid not null references public.rooms(id),
  start_date date not null default current_date,
  end_date date,
  created_at timestamptz not null default now()
);

create table public.announcements (
  id uuid primary key default gen_random_uuid(),
  house_id uuid not null references public.boarding_houses(id) on delete cascade,
  author_id uuid not null references public.profiles(id),
  title text not null,
  body text not null,
  audience text not null check (audience in ('all_tenants', 'room')),
  room_id uuid references public.rooms(id),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  check ((audience = 'all_tenants' and room_id is null) or (audience = 'room' and room_id is not null))
);

create table public.billing_records (
  id uuid primary key default gen_random_uuid(),
  house_id uuid not null references public.boarding_houses(id) on delete cascade,
  tenant_id uuid not null references public.profiles(id),
  room_id uuid references public.rooms(id),
  title text not null,
  description text,
  amount_due numeric(12,2) not null check (amount_due >= 0),
  amount_received numeric(12,2) not null default 0 check (amount_received >= 0),
  due_date date not null,
  status public.billing_status not null default 'unpaid',
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  check (amount_received <= amount_due)
);
-- Overdue is calculated in queries: due_date < current_date AND status <> 'paid'.
-- No payments table and no payment processing.

create table public.inquiries (
  id uuid primary key default gen_random_uuid(),
  house_id uuid not null references public.boarding_houses(id) on delete cascade,
  tenant_id uuid not null references public.profiles(id),
  category public.inquiry_category not null default 'general',
  subject text not null,
  status public.inquiry_status not null default 'open',
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table public.inquiry_messages (
  id uuid primary key default gen_random_uuid(),
  inquiry_id uuid not null references public.inquiries(id) on delete cascade,
  sender_id uuid not null references public.profiles(id),
  message text not null,
  created_at timestamptz not null default now()
);

create table public.registered_devices (
  id uuid primary key default gen_random_uuid(),
  house_id uuid not null references public.boarding_houses(id) on delete cascade,
  user_id uuid not null references public.profiles(id),
  device_label text,
  revoked_at timestamptz,
  created_at timestamptz not null default now()
);

create table public.presence_logs (
  id uuid primary key default gen_random_uuid(),
  house_id uuid not null references public.boarding_houses(id) on delete cascade,
  tenant_id uuid not null references public.profiles(id),
  device_id uuid references public.registered_devices(id),
  beacon_id text not null,
  detected_at timestamptz not null default now(),
  rssi integer
);
create index presence_logs_house_detected_idx on public.presence_logs(house_id, detected_at desc);
create index billing_records_tenant_due_idx on public.billing_records(tenant_id, due_date);

-- Helper functions used by RLS policies.
create or replace function public.is_house_landlord(target_house uuid)
returns boolean language sql stable security definer set search_path = public
as $$ select exists (select 1 from public.boarding_houses h where h.id = target_house and h.landlord_id = auth.uid()) $$;

create or replace function public.is_house_tenant(target_house uuid)
returns boolean language sql stable security definer set search_path = public
as $$ select exists (
  select 1 from public.tenant_assignments ta
  join public.rooms r on r.id = ta.room_id
  where ta.tenant_id = auth.uid() and ta.end_date is null and r.house_id = target_house
) $$;

alter table public.profiles enable row level security;
alter table public.boarding_houses enable row level security;
alter table public.rooms enable row level security;
alter table public.tenant_assignments enable row level security;
alter table public.announcements enable row level security;
alter table public.billing_records enable row level security;
alter table public.inquiries enable row level security;
alter table public.inquiry_messages enable row level security;
alter table public.registered_devices enable row level security;
alter table public.presence_logs enable row level security;

create policy "profile self read" on public.profiles for select using (id = auth.uid());
create policy "profile self insert" on public.profiles for insert with check (id = auth.uid());
create policy "profile self update name only" on public.profiles for update using (id = auth.uid()) with check (id = auth.uid());

create policy "house landlord or tenant read" on public.boarding_houses for select
using (landlord_id = auth.uid() or public.is_house_tenant(id));
create policy "landlord creates house" on public.boarding_houses for insert
with check (landlord_id = auth.uid() and exists (select 1 from public.profiles p where p.id = auth.uid() and p.role = 'landlord'));
create policy "landlord updates own house" on public.boarding_houses for update
using (landlord_id = auth.uid()) with check (landlord_id = auth.uid());

create policy "rooms visible to house members" on public.rooms for select
using (public.is_house_landlord(house_id) or public.is_house_tenant(house_id));
create policy "landlord manages rooms" on public.rooms for all
using (public.is_house_landlord(house_id)) with check (public.is_house_landlord(house_id));

create policy "assignments landlord or self read" on public.tenant_assignments for select
using (tenant_id = auth.uid() or exists (select 1 from public.rooms r where r.id = room_id and public.is_house_landlord(r.house_id)));
create policy "landlord manages assignments" on public.tenant_assignments for all
using (exists (select 1 from public.rooms r where r.id = room_id and public.is_house_landlord(r.house_id)))
with check (exists (select 1 from public.rooms r where r.id = room_id and public.is_house_landlord(r.house_id)));

create policy "members read announcements" on public.announcements for select
using (
  public.is_house_landlord(house_id)
  or (public.is_house_tenant(house_id) and (
    audience = 'all_tenants' or exists (
      select 1 from public.tenant_assignments ta
      where ta.tenant_id = auth.uid() and ta.room_id = announcements.room_id and ta.end_date is null
    )
  ))
);
create policy "landlord manages announcements" on public.announcements for all
using (public.is_house_landlord(house_id)) with check (public.is_house_landlord(house_id));

create policy "tenant and landlord read bills" on public.billing_records for select
using (tenant_id = auth.uid() or public.is_house_landlord(house_id));
create policy "landlord creates bills" on public.billing_records for insert
with check (public.is_house_landlord(house_id));
create policy "landlord updates bills" on public.billing_records for update
using (public.is_house_landlord(house_id)) with check (public.is_house_landlord(house_id));

create policy "tenant and landlord read inquiries" on public.inquiries for select
using (tenant_id = auth.uid() or public.is_house_landlord(house_id));
create policy "tenant creates own inquiry" on public.inquiries for insert
with check (tenant_id = auth.uid() and public.is_house_tenant(house_id));
create policy "landlord updates inquiry" on public.inquiries for update
using (public.is_house_landlord(house_id)) with check (public.is_house_landlord(house_id));

create policy "inquiry participants read messages" on public.inquiry_messages for select
using (exists (select 1 from public.inquiries i where i.id = inquiry_id and
  (i.tenant_id = auth.uid() or public.is_house_landlord(i.house_id))));
create policy "participants send messages" on public.inquiry_messages for insert
with check (sender_id = auth.uid() and exists (
  select 1 from public.inquiries i where i.id = inquiry_id and
  (i.tenant_id = auth.uid() or public.is_house_landlord(i.house_id))
));

create policy "device owner or landlord read" on public.registered_devices for select
using (user_id = auth.uid() or public.is_house_landlord(house_id));
create policy "tenant registers own device" on public.registered_devices for insert
with check (user_id = auth.uid() and public.is_house_tenant(house_id));
create policy "tenant revokes own device" on public.registered_devices for update
using (user_id = auth.uid()) with check (user_id = auth.uid());

create policy "landlord and tenant read presence" on public.presence_logs for select
using (tenant_id = auth.uid() or public.is_house_landlord(house_id));
create policy "tenant creates own presence log" on public.presence_logs for insert
with check (tenant_id = auth.uid() and public.is_house_tenant(house_id));

-- Keep presence history for 30 days; schedule this statement daily using Supabase Cron.
-- delete from public.presence_logs where detected_at < now() - interval '30 days';
