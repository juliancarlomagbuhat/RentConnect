<div align="center">

<img src="images/banner.svg" alt="RentConnect: A Smart Dormitory Management System" width="100%" />

<br/>

**RentConnect: A Smart Dormitory Management System**

![Kotlin](https://img.shields.io/badge/Kotlin-2.2.21-0F766E?style=flat-square&logo=kotlin&logoColor=white&labelColor=292524)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202025.12.00-0F766E?style=flat-square&logo=jetpackcompose&logoColor=white&labelColor=292524)
![Material 3](https://img.shields.io/badge/Material-3-0F766E?style=flat-square&logo=materialdesign&logoColor=white&labelColor=292524)
![Hilt](https://img.shields.io/badge/Hilt-2.57.2-0F766E?style=flat-square&labelColor=292524)
![Supabase](https://img.shields.io/badge/Supabase-Auth%20%C2%B7%20Storage-F97316?style=flat-square&logo=supabase&logoColor=white&labelColor=292524)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-RLS-78716C?style=flat-square&logo=postgresql&logoColor=white&labelColor=292524)

![License](https://img.shields.io/badge/License-MIT-F97316?style=flat-square&labelColor=292524)
![Platform](https://img.shields.io/badge/Platform-Android-0F766E?style=flat-square&logo=android&logoColor=white&labelColor=292524)
![SDG](https://img.shields.io/badge/SDG-9%20%C2%B7%2011-F97316?style=flat-square&labelColor=292524)

[Overview](#project-overview) · [Objectives](#objectives) · [Mobile Computing Concepts](#mobile-computing-concepts) · [Features](#features-and-functionalities) · [How It Works](#how-the-system-works) · [Tech](#technology-stack) · [User Guide](#user-guide) · [Developers](#developers)

</div>

<p align="center"><img src="docs/images/divider.svg" alt="" width="100%" /></p>

<h2 align="center">Project Overview</h2>
<p align="center"><sub>From manual records to one connected system</sub></p>

Many dormitories in the Philippines still manage tenant records, rent payments, announcements and maintenance requests by hand, which can lead to misplaced records, delayed announcements and slow responses to concerns.

RentConnect is an Android app for landlords/administrators and tenants. It keeps rooms, tenant assignments, billing records, announcements and inquiries in one cloud-backed system, and uses Bluetooth Low Energy (BLE) to show which tenants were recently detected near the dormitory.

<p align="center"><b>Register → Assign → Announce → Bill → Resolve → Monitor</b></p>

> [!NOTE]
> RentConnect does not process online payments.

<p align="center"><img src="docs/images/divider.svg" alt="" width="100%" /></p>

<h2 align="center">Objectives</h2>
<p align="center"><sub>What RentConnect sets out to achieve</sub></p>

**General objective:** To develop a mobile-based Smart Dormitory Management System that improves communication and streamlines dormitory management for both residents and administrators.

<details>
<summary><b>Read the 3 specific objectives</b></summary>

<br/>

1. To provide residents with a mobile platform for monitoring rent and utility payment status, submitting maintenance requests, and receiving dormitory announcements.
2. To enable dormitory administrators to efficiently manage tenant records, room occupancy, payments, maintenance concerns, and to view resident check-in records, through a centralized system.
3. To integrate mobile computing technologies such as Bluetooth, Wi-Fi, and cellular communication to support convenient access, BLE-based resident check-in, and secure data synchronization.

</details>

<p align="center"><img src="docs/images/divider.svg" alt="" width="100%" /></p>

<h2 align="center">Global Goals and Users</h2>
<p align="center"><sub>The goals RentConnect supports, and who it serves</sub></p>

| Category | Details |
|---|---|
| **Supported Sustainable Development Goals (SDGs)** | **SDG 11: Sustainable Cities and Communities** – Supports accessible and organized housing management by improving the connection between landlords and tenants. <br><br> **SDG 9: Industry, Innovation and Infrastructure** – Promotes digital innovation through a technology-based platform for efficient boarding house management and communication. |
| **Primary Users** | **Landlords / Administrators** – Manage rooms, tenant information, billing records, announcements, and inquiries. <br><br> **Tenants** – View available rooms, check payment information, send requests or inquiries, and receive announcements. |

<p align="center"><img src="docs/images/divider.svg" alt="" width="100%" /></p>

<h2 align="center">Mobile Computing Concepts</h2>
<p align="center"><sub>How each connection is used in the app</sub></p>

| Concept | Role in RentConnect |
|:--|:--|
| 🔁 **Basic data communication** | Records the landlord creates (bills, announcements, room assignments) go to the cloud database, and the tenant's phone loads them. Tenant inquiries with up to 3 photos travel the other way. The two phones never talk to each other directly. |
| 📱 **Cellular (4G/5G)** | Tenants away from the dormitory can still check balances, read announcements and submit inquiries over mobile data. Landlords can manage records from outside the building. |
| 📶 **Wi-Fi** | The app needs an active internet connection to reach the database. Without it, actions that need the server wait until the connection returns. |
| 🔵 **Bluetooth Low Energy** | The landlord's device advertises as the beacon. A tenant's enrolled phone, with consent, scans for it and uploads a sighting with the time and signal strength, so the landlord sees who was recently detected nearby. |

<p align="center"><img src="docs/images/divider.svg" alt="" width="100%" /></p>

<h2 align="center">Features and Functionalities</h2>
<p align="center"><sub>Eight features, from sign-in to presence</sub></p>

| 🚀 Feature | Description |
|---|---|
|  Authentication | Secure login with role-based access |
|  Room Management | Manage room availability and assignments |
|  Tenant Management | Organize tenant records and occupancy |
|  Announcements | Share important dorm updates |
|  Billing Records | Track payments and balances |
|  Maintenance Requests | Submit and resolve concerns |
|  BLE Monitoring | Detect nearby enrolled residents |

</details>

<p align="center"><img src="docs/images/divider.svg" alt="" width="100%" /></p>

<h2 align="center">System Architecture</h2>

<p align="center">
<sub>How users, mobile devices, BLE, and cloud services communicate</sub>
</p>

```mermaid
flowchart TD
    A([Open app]):::start --> B[Log in or register with invite code]
    B --> C{Supabase Auth: valid credentials?}:::decision
    C -- No --> X[Show error]:::error --> B
    C -- Yes --> D{Role checked on the server}:::decision

    D -- Landlord --> L1[Rooms and assignment]:::landlord
    D -- Landlord --> L2[Announcements]:::landlord
    D -- Landlord --> L3[Billing]:::landlord
    D -- Landlord --> L4[Inquiries]:::landlord
    D -- Landlord --> L5[BLE beacon, enrollment QR, presence list]:::landlord

    D -- Tenant --> T1[View payments]:::tenant
    D -- Tenant --> T2[Read announcements]:::tenant
    D -- Tenant --> T3[Submit inquiry]:::tenant
    D -- Tenant --> T4[Enroll device, start presence monitoring]:::tenant

    L1 & L2 & L3 & L4 & L5 <-->|HTTPS| S[(Supabase: PostgreSQL with Row Level Security)]:::db
    T1 & T2 & T3 <-->|HTTPS| S
    T4 -->|Upload sighting| S

    L5 -. BLE advertisement .-> T4
    S -.-> N[If the internet is lost, server actions wait until it is restored]:::note

    classDef start fill:#0F766E,stroke:#0F766E,color:#FFFBF5
    classDef decision fill:#F97316,stroke:#F97316,color:#292524
    classDef landlord fill:#CCFBF1,stroke:#0F766E,color:#292524
    classDef tenant fill:#FFEDD5,stroke:#F97316,color:#292524
    classDef db fill:#292524,stroke:#292524,color:#FFFBF5
    classDef error fill:#FEE2E2,stroke:#EF4444,color:#292524
    classDef note fill:#FFFBF5,stroke:#78716C,color:#292524,stroke-dasharray: 4 3
```

<p align="center"><img src="docs/images/divider.svg" alt="" width="100%" /></p>

<h2 align="center">Technology Stack</h2>
<p align="center"><sub>The layers of the building, from the rooftop to the basement</sub></p>

| Layer | Technologies |
|:--|:--|
| **Frontend** | Kotlin 2.2.21 · Jetpack Compose (BOM 2025.12.00) with Material 3 · Navigation Compose 2.9.6 · Hilt 2.57.2 · Coil 2.7.0 · MVVM with repositories and coroutines · Minimum SDK 26, target SDK 36 |
| **Backend** | Supabase Kotlin client 3.5.0 (Auth, Postgres, Storage) over Ktor 3.0.3 and HTTPS |
| **Database** | PostgreSQL on Supabase with Row Level Security · Local storage uses DataStore 1.2.0 for small settings |

</details>

<p align="center"><img src="docs/images/divider.svg" alt="" width="100%" /></p>

<h2 align="center">User Guide</h2>
<p align="center"><sub>Step by step for each user</sub></p>

<h3 align="center">For Landlords and Administrators</h3>

1. Register as a landlord and log in.
2. Add rooms in **Room Management** (room number and monthly rent), and edit or deactivate them when needed.
3. Share your invite code with tenants, then assign each tenant a room in **Tenant Management**.
4. Post announcements in **Create Announcement** (title, details, optional image).
5. Create bills in **Billing Records**, and record the payment after the tenant pays outside the app.
6. Open inquiries and mark them **In Progress** or **Resolved**.
7. In **Tenant Presence**, set up your device as the beacon, generate an enrollment QR for each tenant, and check the "Who is currently detected?" list.

<h3 align="center">For Tenants</h3>

1. Register with the landlord's invite code and log in.
2. Open **Payments** to see your balance, due date and paid records.
3. Open **Requests**, create an inquiry with a category, description, up to 3 photos and priority, and track its status.
4. Open **News** to read announcements.
5. Optional: open **Device & Presence Monitoring**, grant Bluetooth permission, scan the landlord's QR code and start monitoring. You can stop at any time.


<p align="center"><img src="docs/images/divider.svg" alt="" width="100%" /></p>

<h2 align="center">Recommendation</h2>
<p align="center"><sub>Where RentConnect can grow next</sub></p>

1. Add **push notifications** (Firebase Cloud Messaging) so tenants are informed even when the app is closed.
2. Add **offline viewing and queued changes** through local caching and synchronization.
3. Use a **dedicated low-cost hardware beacon** and test BLE on more devices for more reliable detection.

<p align="center"><img src="docs/images/divider.svg" alt="" width="100%" /></p>

<a name="developers"></a>

<h2 align="center">Developers</h2>

<p align="center">
  <sub>Group 6 · CS 3104 · Batangas State University, Alangilan Campus</sub>
</p>

<table align="center">
<tr><td width="50%" align="center" valign="top">

<br>
<img src="https://github.com/juliancarlomagbuhat.png?size=120" width="100" height="100">
<br>
<b>Julian Carlo C. Magbuhat</b>
<br>
<a href="https://github.com/juliancarlomagbuhat">
<sub>@juliancarlomagbuhat</sub>
</a> <br><br>
<img src="https://img.shields.io/badge/Group_Leader-087987?style=flat-square">
<br>
<img src="https://img.shields.io/badge/Backend_Development-3DB86B?style=flat-square">
<br>
<img src="https://img.shields.io/badge/Admin_Module-F47B61?style=flat-square">
<br>
<img src="https://img.shields.io/badge/BLE_Integration-8A2BE2?style=flat-square">
<br>
<sub>
Leads backend development, manages the admin module,
and integrates BLE functionality.
</sub>

<br><br>

</td>

<td width="50%" align="center" valign="top">

<br>
<img src="https://github.com/nielaalena.png?size=120" width="100" height="100">
<br>
<b>Niela Alena V. De Gracia</b>
<br>
<a href="https://github.com/nielaalena">
<sub>@nielaalena</sub>
</a> <br><br>

<img src="https://img.shields.io/badge/Project_Manager-087987?style=flat-square">
<br>
<img src="https://img.shields.io/badge/UI%2FUX_Designer-F47B61?style=flat-square">
<br>
<img src="https://img.shields.io/badge/Mobile_Developer-3DB86B?style=flat-square">
<br>
<sub>
Handles project coordination, UI/UX design,
and mobile application development.
</sub>

<br><br>

</td>
</table>
</div>

<p align="center"><img src="docs/images/divider.svg" alt="" width="100%" /></p>

<h2 align="center">License</h2>

<p align="center">This project is licensed under the <b>MIT License</b>.</p>

<p align="center"><img src="docs/images/divider.svg" alt="" width="100%" /></p>
