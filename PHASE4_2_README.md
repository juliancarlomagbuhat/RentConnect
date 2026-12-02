# RentConnect Phase 4.2 – Automatic Presence Monitoring

## Included
- Tenant BLE foreground service with persistent notification and Stop Monitoring action.
- Automatic start after successful QR enrollment and permission grant.
- Bluetooth adapter state reporting (`bluetooth_off` / `monitoring`).
- Explicit stop reporting (`stopped`).
- Permission-loss reporting where Android allows the running process to observe it.
- Boot receiver attempts recovery for previously opted-in monitoring; opening RentConnect also resumes it if the tenant had opted in and BLE permissions remain granted.
- Server-side effective status with a 3-minute freshness window. The landlord dashboard refreshes every 15 seconds.

## Apply Supabase migration
Run `supabase/Phase4_2_Automatic_Presence.sql` after the Phase 3 enrollment and Phase 4.1 detection migrations. It adds monitoring state columns and secured RPC functions. The dashboard RPC checks the authenticated landlord. The 3-minute status is calculated on the server at query time; no cron job is required.

## Android integration
Copy the modified/new files into the existing project, preserving paths. Keep the real `local.properties` file; it is not included. Sync Gradle and rebuild.

## Runtime behavior
- After a tenant accepts device enrollment, Android requests BLE permissions and notification permission, then starts the monitoring foreground service.
- The persistent notification exposes a Stop Monitoring action. The tenant can also stop/resume from the Presence Monitoring screen.
- Bluetooth off/on broadcasts update Supabase when Android delivers the adapter state event.
- The service reports a matching beacon at most once every 60 seconds. If detections stop, the server reports `signal_lost` after 3 minutes.
- If the process is killed, phone powers off, force-stop occurs, or Android blocks background work, no final event may be sent; the server therefore transitions to `signal_lost` after the last detection ages past 3 minutes.

## Important limitations
BLE absence cannot prove a person physically left. `signal_lost` means the registered phone has not reported the beacon within 3 minutes. `bluetooth_off` is only shown when the app successfully reports the radio state. Force-stop and abrupt power loss cannot reliably send an immediate status event. Android/OEM power management may interrupt the foreground service; boot recovery is best-effort, not guaranteed.

## Test sequence
1. Apply SQL.
2. Rebuild and install on tenant and landlord devices.
3. Tenant enrolls device and grants requested permissions; verify persistent notification appears.
4. With landlord beacon active, verify `presence_logs` receives detections and landlord sees Present.
5. Turn tenant Bluetooth off; verify Bluetooth off appears after server refresh.
6. Turn Bluetooth on; verify monitoring resumes and a new detection returns Present.
7. Use Stop Monitoring; verify Monitoring stopped appears.
8. Leave monitoring active but move tenant phone out of beacon range; after 3 minutes verify Signal lost.
9. Reboot tenant phone and confirm whether service recovery works on that device.
