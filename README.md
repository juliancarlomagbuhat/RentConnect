# Boarding House Manager — Phase 2 Foundation

Android app foundation based on the approved Phase 1 architecture.

## Project decisions

- Package: `com.example.boardinghouse`
- Android: compile SDK 36 / target SDK 36 (Android 16), minimum SDK 26
- Kotlin + Jetpack Compose Material 3
- Single Activity, MVVM + Repository architecture
- Hilt dependency injection
- Room local read-cache foundation
- Preferences DataStore for role/onboarding/presence-consent flags
- Navigation Compose foundation
- Supabase Auth, PostgREST and Realtime client dependencies
- Supabase SQL schema and initial RLS policy draft in `supabase/schema.sql`

The app currently contains a minimal launch flow to validate the project foundation. Authentication and the real landlord/tenant workflows are Phase 3 onward.

## Open in Android Studio

1. Extract this ZIP.
2. Open the `BoardingHouseManager` folder in Android Studio.
3. Install Android SDK Platform 36 if Android Studio asks.
4. Use JDK 17 for Gradle.
5. Allow Gradle Sync to download dependencies.
6. Run the `app` configuration on the Android 16 tablet or an emulator.

This source package includes the Gradle wrapper properties. If Android Studio reports that the wrapper JAR is missing, use Android Studio's Gradle wrapper regeneration or run `gradle wrapper --gradle-version 8.13` from a machine with Gradle installed.

## Connect Supabase

1. Create a Supabase project.
2. Open Project Settings → API (or API Keys).
3. Copy the Project URL and the public anon/publishable key.
4. Copy `local.properties.example` to `local.properties` in the project root.
5. Replace the placeholders:
   - `SUPABASE_URL`
   - `SUPABASE_ANON_KEY`
6. Do not put a `service_role` key in this Android project.
7. Open Supabase SQL Editor and run `supabase/schema.sql` on a new project.

`SupabaseProvider` initializes lazily, so the app can open before credentials are configured. RLS is mandatory before connecting real user accounts or data.

## Important Phase 1 rules retained

- The server-side profile role is authoritative. A role chosen on the login screen must only be a check.
- Tenants join using the landlord's invite code; landlord assigns the room.
- Billing is a notice, not payment processing. No payment table.
- Overdue is derived from due date and unpaid/partial status.
- Announcement acknowledgments are not included.
- BLE consent is off by default. Do not infer arrival/departure from BLE.
- Presence retention target is 30 days; "Detected Nearby" window is 15 minutes.
- Offline reads use Room; ordinary writes require internet. Presence sightings will be queued in a later phase.

## Phase 2 checklist

- [ ] Open project in Android Studio
- [ ] Install SDK 36 and JDK 17
- [ ] Gradle Sync succeeds
- [ ] App launches on Android 16 tablet
- [ ] Create Supabase project and add URL/public key
- [ ] Run SQL schema in Supabase
- [ ] Verify Supabase client can be initialized (connection test is completed with Phase 2 integration work)
- [ ] Review/test RLS with separate landlord and tenant accounts before production

## Version note

Dependency versions are pinned rather than dynamic. Android and Supabase SDKs evolve; if Gradle Sync reports a version compatibility issue in your installed Android Studio, share the complete error output before changing versions. Do not upgrade dependencies blindly.
