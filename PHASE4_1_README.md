# RentConnect Phase 4.1 — Foreground BLE Detection

This package builds on the Phase 3.3 tenant QR-enrollment project.

## Included
- Android BLE scan permission declarations (`BLUETOOTH_SCAN` for Android 12+, fine location for Android 6–11).
- Foreground-only tenant BLE scanner filtered by the exact per-house service UUID used by `BleBeaconConfigStore.serviceUuidFor(houseId)`.
- Shared installation ID utility so BLE reports identify the same app installation enrolled during Phase 3.3.
- Tenant screen reachable from the tenant home page: **Presence Monitoring**.
- Supabase RPC client and additive SQL migration `supabase/Phase4_Tenant_BLE_Detection.sql`.
- Client-side report throttle: at most one report per 60 seconds while this screen is open.

## Apply the SQL migration first
1. Open Supabase Dashboard → SQL Editor.
2. Run `supabase/Phase4_Tenant_BLE_Detection.sql`.
3. Confirm the function `report_tenant_presence_detection(uuid, uuid, text, integer)` exists and is executable by `authenticated`, not `anon`.

The function validates `auth.uid()`, the tenant's active enrolled device, consent metadata, and the active room assignment before inserting into `presence_logs`.

## Integrate
Copy the contents of this package over the matching paths in your working Phase 3.3 project. Preserve your existing `local.properties` and never include it in a shared archive. Then Sync Gradle and Build > Make Project.

## Foreground test
1. Install/run on the designated landlord tablet and start its beacon from the landlord Tenant Presence → Beacon Setup card.
2. Confirm the tablet's beacon status says it is running.
3. On the tenant phone, sign in with the enrolled tenant account.
4. Open Tenant Home → Presence Monitoring → Start scanning.
5. Keep the screen open with the devices near each other for up to 60 seconds.
6. Check the app's successful report message and Supabase `presence_logs` for a new row with matching tenant, house, device, and beacon UUID.
7. Confirm the landlord Tenant Presence screen changes to Present after refresh.

## Scope and limitations
This is intentionally a foreground proof-of-functionality milestone. Scanning stops when the screen is left or the app process is closed. Background scanning, a foreground service on tenant phones, reboot recovery, Android battery-policy handling, and ongoing permission UX are not included yet.

The service UUID is an identifier, not a cryptographic secret. BLE advertising is observable and can be imitated; this implementation is suitable for presence indication/prototype testing, not high-assurance proof of physical presence. A missing report is not proof that a tenant has left.

## Android permissions
- Android 12+: user grants Nearby devices / Bluetooth scan permission.
- Android 6–11: location permission is required by Android for BLE scanning; Android location services may also need to be enabled.
- Bluetooth must be enabled on both devices.

`local.properties` is intentionally not included. Keep your own Supabase URL/anon key and SDK path there. Never place the Supabase `service_role` key in the Android app.
