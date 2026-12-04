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
| 1 | *When can I visit for this service?* | Pick an open date and choose Morning or Afternoon |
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
| 🏠 **Home** | Scroll through announcements, search publications, and see the next appointment’s date, Morning or Afternoon session, status and requirements. Quick Access opens the Guide, Jobs, SK Platform and Transparency. |
| 🚨 **Emergency** | Each office has a sample number with a one-tap copy button. |
| 📝 **Report** | Take or choose a photo or video, choose one of six categories, and submit a description, severity and location. Follow the report number in Report History. |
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
- **Transparency** — *Financial Reports*, *People’s Budget*, and *Projects* show published records. The admin supplies the amounts, reporting periods and project updates.

</details>

### 🧑‍💼 Barangay staff dashboard (desktop-friendly)

- **Admin** opens or closes dates, processes bookings and service requests, reviews reports and their attachments, and publishes community announcements and transparency records.
- **SK** publishes youth activities and views appointment availability.
- **BESU** posts jobs, reviews applications, and views appointment availability.

Every staff action becomes visible on the citizen side after refresh.

---

## 🎯 Project Scope

| Level | Item | Notes |
|-------|------|-------|
| ✅ **Must build** | Login with demo accounts (2 residents, 1 official/admin, 1 BESU coordinator, 1 SK officer) | No registration or password recovery |
| ✅ **Must build** | Document appointment booking on admin-opened dates | Up to 100 confirmed requests each morning and 100 each afternoon, shared across documents |
| ✅ **Must build** | Appointment slip (Home, confirmation, Request History) | Same layout everywhere |
| ✅ **Must build** | Rescheduling flow (“Needs Rescheduling” → another available session) | Staff note shown to resident |
| ✅ **Must build** | Report submission, reference number, staff status updates, Report History | Refresh shows latest status |
| ✅ **Must build** | My Requests / My Reports with account isolation | Residents see only their own records |
| ✅ **Must build** | Staff dashboard | Open dates, bookings, requests, reports |
| ✅ **Implemented** | Barangay Guide, Jobs, SK Platform, Transparency | Configurable guide links, staff publications, and local demo events and jobs |
| 🟡 **Sample content** | Emergency contacts | Fictional demo numbers are not callable |
| 🟡 **Simple version** | Facilities, Medical, Transportation requests | Short form, starts as *Submitted* |
| ✅ **Implemented** | Report attachments | Camera capture or photo/video selection, stored with a report reference |
| ✅ **Implemented** | BESU and SK dashboards | Role-specific publishing and appointment availability |
| ⛔ **Out of scope** | Registration, password recovery, extensive profile editing | |

---

## 🧱 Architecture

```mermaid
flowchart LR
    A["Phone / Desktop Browser<br/>HTML + CSS + JavaScript"] -- "HTTP" --> B["Spring Boot<br/>controllers"]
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
| **SQLite** | Stores the appointment calendar, confirmed document bookings and their requirements. It enforces the 100-request limit for each date and session. |

> The browser never decides who may do what. **Java owns permissions, booking rules, status changes, and database operations.**

### Why this stack?

- **Spring Boot Web** serves HTTP requests from browsers on computers and phones.
- **SQLite + JDBC** — a single file database, easy to reset and carry to the defense.
- **Vanilla JS** — no build tools, easy to test on a real phone.

---

## 🎟️ How a Booking Works

An official opens a date. Residents choosing a **Barangay Clearance** see the remaining places for Morning and Afternoon. The 100th confirmation fills its session. Closing and reopening the date preserves earlier confirmations and counts.

The Java schedule saves bookings in SQLite. The diagram includes the planned browser and HTTP steps.

```mermaid
sequenceDiagram
    actor R as Resident
    participant B as Browser (JS)
    participant H as Java Handler
    participant S as BookingService
    participant D as SQLite

    R->>B: Chooses a date and Morning or Afternoon, taps Confirm
    B->>H: POST /api/bookings (requestId, date, session)
    H->>S: Book the resident's document request
    S->>S: Verify the resident owns the request
    S->>D: Check the date is open and reserve a place in one transaction
    alt Session has space
        D-->>S: Success
        S-->>H: Booking with reference number
        H-->>B: 201 Created
        B-->>R: Appointment slip
    else Date closed or session full
        D-->>S: No place available
        S-->>H: Session unavailable
        H-->>B: 409 Conflict
        B-->>R: Choose another session or date
    end
```

**If the official becomes unavailable**

1. Staff marks the booking **Needs Rescheduling** and writes a note.
2. If new bookings must stop for the whole date, staff closes that date.
3. On refresh, the resident’s Home shows a clear alert with the staff note.
4. The resident picks another available date and session.
5. The old booking is closed as **Rescheduled** (kept as history). A new booking is created and linked to it.

> ⚠️ **Appointment status and document readiness are separate.**
> *Appointment Confirmed* means “you have a date and a Morning or Afternoon session to visit.”
> *Ready for Pickup* means “the document can be claimed.”

---

## 🗄️ Data Model

The diagram describes the broader project plan. The implemented appointment tables are defined in [appointments.sql](backend/src/main/resources/db/appointments.sql).

```mermaid
erDiagram
    USERS ||--o{ SERVICE_REQUESTS : submits
    USERS ||--o{ REPORTS : files
    SERVICE_REQUESTS ||--o{ BOOKINGS : has
    APPOINTMENT_DAYS ||--o{ BOOKINGS : receives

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
        string status "Submitted, Approved, Complete, Declined"
        string decline_reason
        string staff_note
        string created_at
    }
    APPOINTMENT_DAYS {
        string appointment_date PK
        boolean open
        int opened_by FK
    }
    BOOKINGS {
        int id PK
        int request_id FK
        string appointment_date FK
        string session "Morning, Afternoon"
        int resident_id FK
        string status "Confirmed, Needs Rescheduling, Rescheduled, Cancelled, Claimed, Declined"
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

### Requests, appointment dates and bookings

| Thing | Meaning | Created by |
|-------|---------|------------|
| **Request** | *What* the resident wants (e.g., Barangay Clearance) | Resident |
| **Appointment date** | A day open for Morning and Afternoon appointments | Official/admin |
| **Booking** | A confirmed place for one request on the chosen date and session | System, after rules pass |

### Session capacity

`AppointmentRepository.book` starts a SQLite write transaction before checking the open date and the session count. If two residents compete for the 100th place, the second writer sees the first confirmation when its turn begins. A database trigger also checks the limit before accepting a booking. Morning ends at noon in Manila. Officials can close the date earlier when bookings finish for the day.

---

## ☕ Java Class Map (planned)

| Class | Owns | Example responsibility |
|-------|------|------------------------|
| `User` | Identity and role | Knows if someone is a resident or staff |
| `Report` | Report data and its allowed status moves | `Submitted → In Progress → Resolved`; rejects invalid jumps |
| `ServiceRequest` | Request data and document readiness | Tracks status separately from the appointment |
| `AppointmentSchedule` | Open dates and remaining places per session | Open or close a day and confirm an eligible request |
| `DocumentAppointment` | Resident's appointment slip | Date, session, purpose, status and reference number |
| `ReportService` | Report rules | Only staff change priority and status |
| `RequestRepository` | SQL for requests, dates and bookings | Insert, find by resident, find available sessions |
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
│  Session   Morning                   │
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

### Try an appointment in SQLite

Open PowerShell at the repository root, beside `gradlew.bat`. These commands use JDK 25. With the project's default JDK 26, omit `"-PjavaVersion=25"`. Gradle downloads the SQLite JDBC driver on the first run. The driver lets Java read and write a SQLite file directly.

1. **Make a practice booking.** This opens tomorrow, books Ana a Morning appointment for her first-time job seeker certificate and prints her reference number.

   ```powershell
   .\gradlew.bat -p backend "-PjavaVersion=25" appointmentDemo "-PdemoStep=book"
   ```

2. **Read it in a fresh Java process.** Check that the reference number matches. On the booking day or earlier, a future Morning with one booking has 99 places left and Afternoon has 100. Past sessions show zero available places.

   ```powershell
   .\gradlew.bat -p backend "-PjavaVersion=25" appointmentDemo "-PdemoStep=list"
   ```

3. **Inspect what was saved.** The demo prints the path to `backend/build/appointment-demo/appointments.db`. Open it in a SQLite viewer, or use the following read-only query with Python 3.12+ from the repository root.

   ```powershell
   python -m sqlite3 backend/build/appointment-demo/appointments.db "SELECT document_name, appointment_date, session, request_status FROM bookings;"
   ```

The practice file is under Gradle's build directory. The application uses `data/bantay-barangay.db` relative to its working directory, configured by `bantay.appointments.database` in `backend/src/main/resources/application.properties`. Starting with `.\gradlew.bat -p backend "-PjavaVersion=25" bootRun` places it under `backend/data/`. Run the backend tests with `.\gradlew.bat -p backend "-PjavaVersion=25" test`; each booking test uses a temporary database.

With the same `bootRun` command, the report storage component creates `backend/data/report-attachments/` the first time it saves a photo or video. It returns a unique filename for the report to keep. To choose another folder, set `bantay.reports.attachment-directory` in `backend/src/main/resources/application.properties` to an absolute path on the backend computer.

### Follow one booking through the code

For **Other**, pass the document’s specific name when booking. The name appears on the appointment slip. An official marks an approved document request **Complete** when the resident claims it. The slip then shows **Claimed** in history and Home moves on to the next active appointment.

An official can also mark a **Submitted** request **Declined** with a reason. For example, “The school endorsement is missing.” Request History shows the reason, and the declined appointment leaves Home’s upcoming list.

- [AppointmentDemo.java](backend/src/test/java/cachemebaby/example/demo/request/AppointmentDemo.java) shows how an official calls `openDay`, a resident creates a document request, and `book` returns the confirmed slip.
- [AppointmentSchedule.java](backend/src/main/java/cachemebaby/example/demo/request/AppointmentSchedule.java) checks the resident's role, ownership of the request and the selected date and session.
- [AppointmentRepository.java](backend/src/main/java/cachemebaby/example/demo/request/AppointmentRepository.java) uses the request's stable ID to recognize a retry. On a new booking, it saves the confirmation and a copy of that day's document checklist in one transaction. If any step fails, SQLite rolls back that transaction.
- [appointments.sql](backend/src/main/resources/db/appointments.sql) defines four tables. `appointment_days` stores the official's open/closed decision. `bookings` stores one row per confirmed request. `document_requirements` holds the current checklist, and `booking_requirements` preserves what each resident was told to bring. Remaining places are calculated from the saved bookings.

**You will need**

- JDK 26 or JDK 25 with the Gradle option above
- Gradle wrapper included in this repository
- A modern phone or desktop browser

### Sign in to the local portal

From the repository root, start the backend with the `local` profile.

```powershell
.\gradlew.bat -p backend "-PjavaVersion=25" bootRun "--args=--spring.profiles.active=local"
```

Open [Sign in](http://localhost:8080/login), choose **Demo accounts**, pick a profile, and press **Sign in**. The local demo emails are aliases for the five existing account IDs. SQLite stores the credential hashes and associates each resident’s records with that ID.

| Role | Demo email | Demo password |
|------|------------|---------------|
| Resident | `andreibarican@demo.com` | `AndreiDemo2!` |
| Resident | `glennguinoban@demo.com` | `GlennDemo3!` |
| SK officer | `endreacastillo@demo.com` | `EndreaDemo5!` |
| BESU coordinator | `liambuendia@demo.com` | `LiamDemo4!` |
| Official / admin | `noahserrano@demo.com` | `NoahDemo1!` |

To try a booking, sign in as the admin and open a date in **Appointments**. Sign in as a resident, open **Request → Documents**, and choose Morning or Afternoon. The admin can approve it and mark it complete when the resident claims the document. SK and BESU see the available sessions on their dashboards.

To try a report, tap **Report**, take or choose a photo or video, and select a category. Submit the details and check **Account → Report History**. The admin can open the attachment and move the report through Acknowledged, In Progress and Resolved. The file is stored in `backend/data/report-attachments/`.

SK publishes activities in **Activities**. BESU posts jobs in **Jobs** and reviews applicants in **Applications**. The admin publishes project updates, budgets, financial reports and announcements. Residents can search published records from Home. To point the guide cards at your barangay’s Google Sites, set `bantay.guide.registration-url` and `bantay.guide.benefits-url` to their HTTPS addresses in `application.properties`. The default destinations are [PhilHealth membership](https://www.philhealth.gov.ph/members/) and [SSS](https://www.sss.gov.ph/).

### Check the connection from a phone

1. Start the backend using the `bootRun` command above and leave it running.
2. On the computer, open `http://localhost:8080/api/status`. The page should say “Bantay Barangay is running.”
3. Connect the phone to the same Wi-Fi. On the computer, run `ipconfig` in PowerShell and find the IPv4 address under the active Wi-Fi adapter.
4. On the phone, open `http://<computer-ip>:8080/api/status`, replacing `<computer-ip>` with that address. If only the computer can connect, check whether Windows Firewall allows Java on your private network and whether your Wi-Fi permits devices to reach each other.

Once the status page opens, visit `http://<computer-ip>:8080/login` on the phone. Mobile browsers use their native camera or file picker. **Choose photo or video** also lets the resident attach existing media. Emergency displays the design’s sample numbers and the paper button copies the selected number.

---

## ✅ Test and Defense Checklist

- [ ] **Session capacity:** with 99 confirmed requests, two residents book at once and only one gets the last place
- [ ] **Rescheduling:** staff marks *Needs Rescheduling*, Home shows the alert and note, resident picks another session, old booking becomes *Rescheduled*
- [ ] **Status updates:** staff changes report and request status, resident sees it after refresh
- [ ] **Account isolation:** Resident B cannot open Resident A’s reports, requests, or slips
- [ ] **Persistence:** restart the Java server, all data is still there
- [ ] **Phone usability:** all five tabs, booking, and report form work on a real phone
- [ ] **Staff-only actions:** a resident cannot call staff endpoints

---

## 🗓️ Roadmap

- [x] Browser → Java → SQLite workflows
- [x] Resident, official/admin, SK and BESU sign-in
- [x] Document bookings, appointment slips and collection tracking
- [ ] Rescheduling an existing appointment
- [x] Reports and staff status updates
- [x] Other requests, Account history, and community publications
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

- Citizen-service inspiration from **MyNagaApp**. The resident interface uses artwork exported from the team's Figma file. The Emergency copy button uses the Lucide Copy icon.
- Poppins, Allura, League Spartan, Inter and Poly are bundled with their licenses under `frontend/assets/art/`.

## 📄 License

This is an academic project. Add a license here (for example MIT) once your team agrees.
