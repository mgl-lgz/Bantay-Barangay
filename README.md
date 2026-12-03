<div align="center">

# 🏛️ Bantay Barangay

A mobile-first citizen-service website for **one Philippine barangay**.
Book hall appointments, track community reports, and read barangay projects and finances from your phone.

![Java](https://img.shields.io/badge/Java-backend-444?style=for-the-badge&logo=openjdk&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-JDBC-444?style=for-the-badge&logo=sqlite&logoColor=white)
![HTML5](https://img.shields.io/badge/HTML%20%7C%20CSS-frontend-444?style=for-the-badge&logo=html5&logoColor=white)
![JavaScript](https://img.shields.io/badge/Vanilla-JavaScript-444?style=for-the-badge&logo=javascript&logoColor=white)
![Status](https://img.shields.io/badge/status-in%20development-yellow?style=for-the-badge)

[The Problem](#-the-problem) · [Features](#-features) · [Scope](#-project-scope) · [Architecture](#-architecture) · [Booking Flow](#-how-a-booking-works) · [Data Model](#-data-model) · [Getting Started](#-getting-started) · [Roadmap](#-roadmap) · [Team](#-team)

</div>

---

## 📌 The Problem

A resident travels to the barangay hall, waits in line, and only then learns that the service is closed or the official is out.

Bantay Barangay lets residents answer three questions **before leaving home**:

| # | Question | Answer on the website |
|---|----------|-----------------------|
| 1 | *Can I book a time for this service?* | Pick a staff-published date and time slot |
| 2 | *Is my appointment still confirmed?* | Current status on Home, with a “Needs Rescheduling” alert |
| 3 | *What is my visit for, and what should I bring?* | Appointment slip with purpose and requirements |

Two more goals support the main one:

- 📣 **Track reported community concerns** from submission to resolution
- 📊 **Make barangay projects and financial information easier to read**

---

## ✨ Features

### 👤 Citizen website

After login, five persistent bottom tabs:

| Tab | What residents can do |
|-----|-----------------------|
| 🏠 **Home** | See the next appointment first (schedule, purpose, status, requirements) or tap **Book an appointment**. Shortcuts to request a service and report a concern. Browse **Barangay Guide**, **Jobs**, **SK Platform**, and **Transparency**. |
| 🚨 **Emergency** | Contacts grouped by Hospitals, Fire, and Barangay Officials, with office name and number. Tap-to-call only for verified contacts. |
| 📝 **Report** | One form, six categories, with description, severity, and location or landmark. Receive a reference number and follow status in Report History. |
| 📄 **Request** | Barangay Facilities, Medical Assistance, Transportation Assistance, and **Documents** (the main appointment workflow). |
| 👥 **Account** | Basic account details, **My Reports**, and **My Requests**, each showing reference number, date, status, and staff note. |

<details>
<summary><b>Report categories</b></summary>

Waste Management · Environment · Barangay Services and Facilities · Public Infrastructure · Community Safety · Public Behavior

</details>

<details>
<summary><b>Home sections</b></summary>

- **Barangay Guide** — *ID Registration & Licenses* and *Benefits & Contributions* (independently selectable)
- **Jobs** — BESU-managed job listings and details
- **SK Platform** — programs and posts from SK officials
- **Transparency** — *Financial Reports*, *People’s Budget*, and *Projects*, each with sample records showing reporting period, budget, project status, or last update

For the first demo these use clearly labeled sample content.

</details>

### 🧑‍💼 Barangay staff dashboard (desktop-friendly)

- Publish appointment slots
- View bookings
- Mark an appointment **Needs Rescheduling** with a note
- Review service requests
- Review report severity, set working **priority**, and update status

Every staff action becomes visible on the citizen side after refresh.

---

## 🎯 Project Scope

| Level | Item | Notes |
|-------|------|-------|
| ✅ **Must build** | Login with pre-registered demo accounts (2 residents + 1 staff) | No registration or password recovery |
| ✅ **Must build** | Document appointment booking with slot publishing | One resident per slot, enforced in the database |
| ✅ **Must build** | Appointment slip (Home, confirmation, Request History) | Same layout everywhere |
| ✅ **Must build** | Rescheduling flow (“Needs Rescheduling” → new slot) | Staff note shown to resident |
| ✅ **Must build** | Report submission, reference number, staff status updates, Report History | Refresh shows latest status |
| ✅ **Must build** | My Requests / My Reports with account isolation | Residents see only their own records |
| ✅ **Must build** | Staff dashboard | Slots, bookings, requests, reports |
| 🟡 **Sample content** | Barangay Guide, Jobs, SK Platform, Transparency | Static or seeded data, labeled as sample |
| 🟡 **Sample content** | Emergency contacts | Fictional demo numbers are not callable |
| 🟡 **Simple version** | Facilities, Medical, Transportation requests | Short form, starts as *Pending Review* |
| 🔵 **Stretch** | Photo attachment for reports | After the basic report workflow works |
| 🔵 **Stretch** | BESU and SK editing tools | Possible extension |
| ⛔ **Out of scope** | Registration, password recovery, extensive profile editing | |

---

## 🧱 Architecture

```mermaid
flowchart LR
    A["Phone / Desktop Browser<br/>HTML + CSS + JavaScript"] -- "fetch (JSON)" --> B["Java HttpServer<br/>handlers"]
    B --> C["Services<br/>rules and permissions"]
    C --> D["Repositories<br/>JDBC"]
    D --> E[("SQLite file")]
```

**Who is responsible for what**

| Layer | Responsibility |
|-------|----------------|
| **JavaScript** | Draw screens, handle taps, send `fetch` requests, show results |
| **Handlers** | Read the request, call a service, return JSON |
| **Services** | Booking rules, permissions, report status changes |
| **Repositories** | All SQL and JDBC code |
| **SQLite** | Stores data and enforces the final one-resident-per-slot rule |

> The browser never decides who may do what. **Java owns permissions, booking rules, status changes, and database operations.**

### Why this stack?

- **JDK `HttpServer`** — no framework to learn, fits a one-month classroom demo.
- **SQLite + JDBC** — a single file database, easy to reset and carry to the defense.
- **Vanilla JS** — no build tools, easy to test on a real phone.

---

## 🎟️ How a Booking Works

Booking a **Barangay Clearance**:

```mermaid
sequenceDiagram
    actor R as Resident
    participant B as Browser (JS)
    participant H as Java Handler
    participant S as BookingService
    participant D as SQLite

    R->>B: Chooses Barangay Clearance and a slot, taps Confirm
    B->>H: POST /api/bookings (slotId, documentType)
    H->>S: book(residentId, slotId)
    S->>S: Check login, role, and slot is Open
    S->>D: INSERT request and booking (one transaction)
    alt Slot still free
        D-->>S: Success
        S-->>H: Booking with reference number
        H-->>B: 201 Created
        B-->>R: Appointment slip
    else Slot just taken
        D-->>S: UNIQUE constraint failed
        S-->>H: SlotTakenException
        H-->>B: 409 Conflict
        B-->>R: "Kakakuha lang ng ibang resident. Pumili ng ibang oras."
    end
```

**If the official becomes unavailable**

1. Staff marks the booking **Needs Rescheduling** and writes a note.
2. The old slot becomes **Unavailable**, so nobody else can book it.
3. On refresh, the resident’s Home shows a clear alert with the staff note.
4. The resident picks a new open slot.
5. The old booking is closed as **Rescheduled** (kept as history). A new booking is created and linked to it.

> ⚠️ **Appointment status and document readiness are separate.**
> *Appointment Confirmed* means “you have a time to visit.”
> *Ready for Pickup* means “the document can be claimed.”

---

## 🗄️ Data Model

```mermaid
erDiagram
    USERS ||--o{ SERVICE_REQUESTS : submits
    USERS ||--o{ REPORTS : files
    SERVICE_REQUESTS ||--o{ BOOKINGS : has
    APPOINTMENT_SLOTS ||--o{ BOOKINGS : receives

    USERS {
        int id PK
        string username
        string password_hash
        string role "RESIDENT or STAFF"
        string full_name
    }
    SERVICE_REQUESTS {
        int id PK
        string reference_no
        int resident_id FK
        string category
        string document_type
        string document_status "Not Started, Processing, Ready for Pickup"
        string status "Pending Review, Approved, Closed"
        string staff_note
        string created_at
    }
    APPOINTMENT_SLOTS {
        int id PK
        string document_type
        string slot_date
        string start_time
        string end_time
        string official_name
        string status "Open, Unavailable"
    }
    BOOKINGS {
        int id PK
        int request_id FK
        int slot_id FK
        int resident_id FK
        string status "Confirmed, Needs Rescheduling, Rescheduled, Cancelled"
        int rescheduled_from FK
        string staff_note
    }
    REPORTS {
        int id PK
        string reference_no
        int resident_id FK
        string category
        string description
        string resident_severity
        string staff_priority
        string status "Submitted, In Progress, Resolved"
        string location
        string staff_note
        string created_at
    }
```

### Request vs. slot vs. booking

| Thing | Meaning | Created by |
|-------|---------|------------|
| **Request** | *What* the resident wants (e.g., Barangay Clearance) | Resident |
| **Appointment slot** | *When* the barangay can serve (date, time, official) | Staff |
| **Booking** | The link that says *this request will use this slot* | System, after rules pass |

### Where the double-booking rule lives

Java checks first for a friendly message, but the **database has the last word**:

```sql
CREATE UNIQUE INDEX one_active_booking_per_slot
ON bookings(slot_id)
WHERE status IN ('Confirmed', 'Needs Rescheduling');
```

Even if two residents tap **Confirm** at the same moment, only one insert succeeds.

---

## ☕ Java Class Map (planned)

| Class | Owns | Example responsibility |
|-------|------|------------------------|
| `User` | Identity and role | Knows if someone is a resident or staff |
| `Report` | Report data and its allowed status moves | `Submitted → In Progress → Resolved`; rejects invalid jumps |
| `ServiceRequest` | Request data and document readiness | Tracks status separately from the appointment |
| `AppointmentSlot` | Date, time, official, availability | `markUnavailable()` |
| `Booking` | Link between request and slot | Holds status and the previous booking link |
| `BookingService` | Booking rules | Slot must be open, resident owns the request, handles conflicts, runs reschedule |
| `ReportService` | Report rules | Only staff change priority and status |
| `RequestRepository` | SQL for requests, slots, bookings | Insert, find by resident, find open slots |
| `ReportRepository` | SQL for reports | Insert, list by resident, update status |

**Design choice we can defend:** no inheritance tree. Reports and requests have different rules, so they are separate classes. Encapsulation (status moves go through methods) and clear service/repository roles are enough.

---

## 🎨 Design

<p align="center">
  <img src="docs/screenshots/home-design.png" alt="Home screen design (Figma)" width="300">
  <br>
  <sub>Home screen design from Figma</sub>
</p>

- **Look:** dark green background with a lighter green appointment card and a scenic header image.
- **Font:** Inter
- **Navigation:** five bottom tabs (Home, Emergency, Report, Request, Account). Report is the highlighted center button in red.
- **Home layout:** the next appointment sits at the top with its schedule and requirements, followed by shortcuts to request a service and report a concern, then Quick Access tiles.
- Readable on small phones, with status shown in **words, not just color**.
- The same appointment slip layout is reused on the confirmation screen, Home, and Request History.

| Color | Hex |
|-------|-----|
| Appointment card green | `#1B7957` to `#136F4F` |
| Nav button green | `#064E3B` |
| Page background (dark green) | `#031E09` to `#0E301E` |
| Report button red | `#B92C2C` |

<!--
SCREENSHOTS: add more images by putting the files in docs/screenshots/ and uncommenting this block.

<table>
  <tr>
    <td><img src="docs/screenshots/login.png" width="220" alt="Login"></td>
    <td><img src="docs/screenshots/booking.png" width="220" alt="Document booking"></td>
    <td><img src="docs/screenshots/slip.png" width="220" alt="Appointment slip"></td>
  </tr>
  <tr>
    <td align="center"><sub>Login</sub></td>
    <td align="center"><sub>Document booking</sub></td>
    <td align="center"><sub>Appointment slip</sub></td>
  </tr>
</table>
-->

```text
┌──────────────────────────────────────┐
│  BARANGAY ____________  APPOINTMENT  │
│  ──────────────────────────────────  │
│  Ref No.   BB-2026-0001              │
│  Service   Barangay Clearance        │
│  Date      Dec 10, 2026 (Thu)        │
│  Time      9:00 – 9:30 AM            │
│  Official  ________________          │
│  Status    ● CONFIRMED               │
│  ──────────────────────────────────  │
│  Dalhin / Bring:                     │
│   ▸ Valid ID                         │
│   ▸ Proof of residency               │
│  [ Change schedule ]                 │
└──────────────────────────────────────┘
```

---

## 🚀 Getting Started

> 🚧 Setup steps will be added once the project structure is final.

**You will need**

- JDK (version to be confirmed)
- SQLite JDBC driver
- A modern phone or desktop browser

**Demo accounts:** two residents and one staff account, pre-registered. Login details will be listed here.

**Testing on a phone:** connect your phone and computer to the same Wi-Fi, find your computer’s local IP address, then open `http://<your-ip>:<port>` on the phone.

---

## ✅ Test and Defense Checklist

- [ ] **Double booking:** two residents book the same slot, only one succeeds, the other is offered another time
- [ ] **Rescheduling:** staff marks *Needs Rescheduling*, Home shows the alert and note, resident picks a new slot, old booking becomes *Rescheduled*
- [ ] **Status updates:** staff changes report and request status, resident sees it after refresh
- [ ] **Account isolation:** Resident B cannot open Resident A’s reports, requests, or slips
- [ ] **Persistence:** restart the Java server, all data is still there
- [ ] **Phone usability:** all five tabs, booking, and report form work on a real phone
- [ ] **Staff-only actions:** a resident cannot call staff endpoints

---

## 🗓️ Roadmap

- [ ] Browser → Java → SQLite working together (small first feature)
- [ ] Login and the two kinds of users (resident and staff)
- [ ] Document booking, appointment slip, and rescheduling
- [ ] Reports and staff status updates
- [ ] Other requests, Account history, and sample content pages
- [ ] Testing on a phone and defense preparation

---

## 👥 Team

| Name | Role | GitHub |
|------|------|--------|
| Member 1 | Backend and database | [@mgl-lgz](https://github.com/mgl-lgz) |
| Member 2 | UI and Documentation | [@butiongiya](https://github.com/butiongiya) |
| Member 3 | Staff dashboard and testing | [@dnvc0](https://github.com/dnvc0) |

*BS Computer Science · Batangas State University*

---

## 🙏 Acknowledgments

- Citizen-service inspiration from **MyNagaApp**. All screens, wording, icons, and artwork in this project are original.
- Font: [Inter](https://fonts.google.com/specimen/Inter) via Google Fonts.

## 📄 License

This is an academic project. Add a license here (for example MIT) once your team agrees.
