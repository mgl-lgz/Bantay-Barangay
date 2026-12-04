<div align="center">

# 🏛️ Bantay Barangay

**A mobile-first website where residents book barangay appointments, track their reports, and see where public funds go.**

![Java](https://img.shields.io/badge/Java-backend-444?style=for-the-badge&logo=openjdk&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-JDBC-444?style=for-the-badge&logo=sqlite&logoColor=white)
![HTML5](https://img.shields.io/badge/HTML%20%7C%20CSS-frontend-444?style=for-the-badge&logo=html5&logoColor=white)
![JavaScript](https://img.shields.io/badge/Vanilla-JavaScript-444?style=for-the-badge&logo=javascript&logoColor=white)
![Status](https://img.shields.io/badge/status-in%20development-yellow?style=for-the-badge)

[About](#-about-the-project) · [Problem](#-problem-being-addressed) · [Objectives](#-project-objectives) · [Users](#-target-users) · [Features](#-main-features) · [Tech](#-technologies-used) · [Team](#-team-members-and-roles) · [OOP](#-oop-concepts-demonstrated) · [Run](#-running-the-program) · [Screenshots](#-sample-screenshots-and-design) · [Limits](#-known-limitations) · [Future](#-future-improvements)

</div>

---

## 📖 About the Project

**Bantay Barangay** is a mobile-first website for one Philippine barangay. Residents use it to book document appointments, report community concerns, send service requests, and read barangay information. Barangay staff use a simple dashboard to publish appointment slots, review requests and reports, and update statuses.

The backend is written in **Java** with the JDK's built-in `HttpServer` and **SQLite** through JDBC. The frontend uses plain HTML, CSS, and JavaScript. Java owns the rules; the browser only shows screens and sends requests.

---

## 📌 Problem Being Addressed

A resident travels to the barangay hall, waits in line, and only then learns that the service is closed or the official is out.

Bantay Barangay lets residents answer three questions **before leaving home**:

| # | Question | Answer on the website |
|---|----------|-----------------------|
| 1 | *Can I book a time for this service?* | Pick a staff-published date and time slot |
| 2 | *Is my appointment still confirmed?* | Next appointment on Home, with the current decision in Request History |
| 3 | *What is my visit for, and what should I bring?* | Appointment slip with purpose and requirements |

Two more goals support the main one:

- 📣 **Track reported community concerns** from submission to resolution
- 📊 **Make barangay projects and financial information easier to read**

---

## 🎯 Project Objectives

1. Let residents **book a time for a barangay service** before leaving home.
2. Let residents see whether an appointment is **still confirmed**, and tell them clearly when it needs rescheduling.
3. Show **what the visit is for and what to bring** on an appointment slip.
4. Help residents **track reported community concerns** using a reference number.
5. Make **barangay projects and financial information** easier to access.
6. Give staff a **simple dashboard** to publish slots, review requests, and update statuses.
7. Apply **abstraction, encapsulation, inheritance, and polymorphism** in a working Java backend.

---

## 👤 Target Users

| User | How they use it | Device |
|------|-----------------|--------|
| **Residents** | Book appointments, report concerns, send requests, check statuses, read barangay information | Mostly phones |
| **Barangay staff** | View session availability and use role-specific tools for bookings, reports, youth activities or job postings | Desktop |

BESU and SK officials are possible future users once editing tools exist. For now their pages use sample content.

---

## ✨ Main Features

### 👤 Citizen website (Phone)

After login, five persistent bottom tabs:

| Tab | What residents can do |
|-----|-----------------------|
| 🏠 **Home** | Scroll through announcements, search publications, and see the next appointment’s date, Morning or Afternoon session, status and requirements. Quick Access opens the Guide, Jobs, SK Platform and Transparency. |
| 🚨 **Emergency** | Each office has a sample number with a one-tap copy button. |
| 📝 **Report** | Take or choose a photo or video, choose one of six categories, and submit a description, severity and location. Follow the report number in Report History. |
| 📄 **Request** | Barangay Facilities, Medical Assistance, Transportation Assistance, and **Documents** (the main appointment workflow). |
| 👥 **Account** | Basic profile details, **Report History**, **Request History**, and Sign out. Each history item shows reference number, date, status, and staff note. |

<details>
<summary><b>Report categories</b></summary>

Waste Management · Environment · Barangay Services and Facilities · Public Infrastructure · Community Safety · Public Behavior

</details>

<details>
<summary><b>Home sections</b></summary>

- **Barangay Guide** — *ID & Registration*, *Benefits & Contributions*, and *Services and Requirements* (selectable cards with an “All” filter)
- **Jobs** — BESU-managed job listings and details
- **SK Platform** — programs and posts from SK officials
- **Transparency** — *Financial Reports*, *People’s Budget*, and *Projects* show published records. The admin supplies the amounts, reporting periods and project updates.

</details>

### 🧑‍💼 Barangay staff dashboard (desktop-friendly)

- **Admin** opens or closes dates, processes bookings and service requests, reviews reports and their attachments, and publishes community announcements and transparency records.
- **SK** publishes youth activities and views appointment availability.
- **BESU** posts jobs, reviews applications, and views appointment availability.

Every staff action becomes visible on the citizen side after refresh.

### Project scope

| Level | Item | Notes |
|-------|------|-------|
| ✅ **Must build** | Login with demo accounts (2 residents, 1 official/admin, 1 BESU coordinator, 1 SK officer) | No registration or password recovery |
| ✅ **Must build** | Document appointment booking on admin-opened dates | Up to 100 confirmed requests each morning and 100 each afternoon, shared across documents |
| ✅ **Must build** | Appointment slip (Home, confirmation, Request History) | Same layout everywhere |
| Planned | Rescheduling flow (“Needs Rescheduling” → another available session) | Staff note shown to resident |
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

## 🔧 Technologies Used

| Area | Technology |
|------|------------|
| **Backend language** | Java |
| **Web server** | JDK built-in `HttpServer` (no Spring Boot) |
| **Database** | SQLite, accessed through JDBC |
| **Build tool** | Gradle (wrapper included in the repository) |
| **Frontend** | HTML, CSS, and vanilla JavaScript (`fetch` for requests) |
| **Typeface** | Inter |
| **UI design** | Figma |
| **Version control** | Git and GitHub |

**Why this stack?** The built-in server and plain JavaScript mean there is no framework to learn on a short deadline, and a single SQLite file is easy to reset and carry to a demo.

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

## 🎫 How a Booking Works

An admin opens a date. A resident chooses a document and a Morning or Afternoon session. SQLite confirms the booking and assigns a reference number while space remains. Each session accepts up to 100 bookings. The admin can approve the request and mark it complete when the resident claims the document. A declined request shows the reason in Request History.

---

## 💾 Data Model

The diagram records the original design proposal. The current booking tables and capacity rules are described below.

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

### Requests, appointment dates and bookings

| Thing | Meaning | Created by |
|-------|---------|------------|
| **Request** | *What* the resident wants (e.g., Barangay Clearance) | Resident |
| **Appointment date** | A day open for Morning and Afternoon appointments | Official/admin |
| **Booking** | A confirmed place for one request on the chosen date and session | System, after rules pass |

### Session capacity

`AppointmentRepository.book` starts a SQLite write transaction before checking the open date and the session count. If two residents compete for the 100th place, the second writer sees the first confirmation when its turn begins. A database trigger also checks the limit before accepting a booking. Morning ends at noon in Manila. Officials can close the date earlier when bookings finish for the day.

---

## 👥 Team Members and Roles

| Name | Role | GitHub |
|------|------|--------|
| Member 1 | Backend and database | [@mgl-lgz](https://github.com/mgl-lgz) |
| Member 2 | UI and Documentation | [@butiongiya](https://github.com/butiongiya) |
| Member 3 | Staff dashboard and testing | [@dnvc0](https://github.com/dnvc0) |

*BS Computer Science · Batangas State University*

---

## ☕ OOP Concepts Demonstrated

The following class diagram and examples describe the team’s proposed OOP design. The current Java implementation is under `backend/src/main/java/cachemebaby/example/demo/`.

### Class diagram

```mermaid
classDiagram
    class User {
        <<abstract>>
        -int id
        -String username
        -String fullName
        +canPublishSlots() boolean
        +homeScreen() String
    }
    class Resident
    class Staff

    class Submission {
        <<abstract>>
        -String referenceNo
        -int residentId
        -String status
        -String staffNote
        +allowedNextStatuses() List
        +changeStatus(String next)
    }
    class Report {
        -String category
        -String residentSeverity
        -String staffPriority
        -String location
    }
    class ServiceRequest {
        -String category
        -String documentType
        -String documentStatus
    }

    class AppointmentSlot {
        -String date
        -String startTime
        -String officialName
        -String status
        +markUnavailable()
    }
    class Booking {
        -String status
        -int rescheduledFrom
    }

    class BookingService
    class RequestRepository {
        <<interface>>
    }
    class JdbcRequestRepository

    User <|-- Resident
    User <|-- Staff
    Submission <|-- Report
    Submission <|-- ServiceRequest
    Resident "1" --> "many" Submission : files
    ServiceRequest "1" --> "many" Booking : has
    AppointmentSlot "1" --> "many" Booking : receives
    BookingService ..> RequestRepository : uses
    JdbcRequestRepository ..|> RequestRepository
```

### Class responsibilities

| Class | Owns | Example responsibility |
|-------|------|------------------------|
| `User` (abstract) | Shared identity: id, username, full name | Defines what every user can do |
| `Resident` | A resident account | Can file reports and requests, sees only their own |
| `Staff` | A staff account | Can publish slots, set priority, and update statuses |
| `Submission` (abstract) | Shared fields: reference number, resident, status, staff note | Guards status changes through `changeStatus()` |
| `Report` | Category, severity, priority, location | `Submitted → In Progress → Resolved` |
| `ServiceRequest` | Category, document type, document readiness | `Pending Review → Approved → Closed`, tracked separately from the appointment |
| `AppointmentSlot` | Date, time, official, availability | `markUnavailable()` |
| `Booking` | Link between one request and one slot | Holds the appointment status and the previous booking link |
| `BookingService` | Booking rules | Slot must be open, resident owns the request, handles conflicts, runs reschedule |
| `ReportService` | Report rules | Only staff change priority and status |
| `RequestRepository` (interface) | The list of database operations the services need | Insert, find by resident, find open slots |
| `JdbcRequestRepository` | The SQLite/JDBC version of that interface | All SQL for requests, slots, and bookings |

### The four OOP pillars in this project

| Pillar | Where it shows up |
|--------|-------------------|
| **Abstraction** | Services depend on the `RequestRepository` interface, not on SQL. `User` and `Submission` are abstract because only their children exist in real life. |
| **Encapsulation** | Fields are private. A submission's status changes only through `changeStatus()`, which rejects invalid jumps. |
| **Inheritance** | `Resident` and `Staff` extend `User`. `Report` and `ServiceRequest` extend `Submission`. Each parent holds fields that really are shared. |
| **Polymorphism** | `canPublishSlots()` and `allowedNextStatuses()` are overridden, so the same call behaves differently for a resident vs. staff, or a report vs. a request. |

**Why inheritance is used here:** `Report` and `ServiceRequest` share a reference number, an owner, a status, and a staff note, but follow different status rules. The parent holds what is shared. The children override what differs. We did not add inheritance anywhere else.

---

## 🚀 Running the Program

Start the local portal from the repository root using the [demo sign-in instructions](#sign-in-to-the-local-portal). To try it on another device, follow the [phone setup](#check-the-connection-from-a-phone).

---

## 📸 Sample Screenshots and Design

Figma designs of the resident screens (phone size).

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/home-design.png" width="200" alt="Home"><br><sub><b>Home</b><br>Next appointment and shortcuts</sub></td>
    <td align="center"><img src="docs/screenshots/emergency.png" width="200" alt="Emergency"><br><sub><b>Emergency</b><br>Contacts with call buttons</sub></td>
    <td align="center"><img src="docs/screenshots/report.png" width="200" alt="Report"><br><sub><b>Report</b><br>Choose a category</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/request.png" width="200" alt="Request"><br><sub><b>Request</b><br>Service categories</sub></td>
    <td align="center"><img src="docs/screenshots/account.png" width="200" alt="Account"><br><sub><b>Account</b><br>Profile and history</sub></td>
    <td align="center"><img src="docs/screenshots/barangay-guide.png" width="200" alt="Barangay Guide"><br><sub><b>Barangay Guide</b><br>IDs, benefits, requirements</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/jobs.png" width="200" alt="Jobs"><br><sub><b>Jobs</b><br>Local job listings</sub></td>
    <td align="center"><img src="docs/screenshots/sk-platform.png" width="200" alt="SK Platform"><br><sub><b>SK Platform</b><br>Announcements and events</sub></td>
    <td align="center"><img src="docs/screenshots/transparency.png" width="200" alt="Transparency"><br><sub><b>Transparency</b><br>Financial reports, budget, projects</sub></td>
  </tr>
</table>

*Login, document booking, the appointment slip, and the staff dashboard are still being designed.*

**Design notes**

- **Look:** a dark green gradient background, soft light-green cards, and nature photo headers.
- **Font:** Inter, with a serif and script accent on some headers.
- **Navigation:** five bottom tabs (Home, Emergency, Report, Request, Account). Report is the highlighted red center button. Inner pages such as Jobs and Guide have a back button.
- **Home layout:** next appointment first, then shortcuts to request a service and report a concern, then Quick Access tiles.
- **Statuses** are shown in **words, not just color** (for example the “Pending” label on requests).
- The same appointment slip is reused on the confirmation screen, Home, and Request History.

| Color | Hex |
|-------|-----|
| Appointment card green | `#1B7957` to `#136F4F` |
| Nav button green | `#064E3B` |
| Page background (dark green) | `#031E09` to `#0E301E` |
| Report button red | `#B92C2C` |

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

- [ ] **Session capacity:** two residents try to book the final place in a session and only one receives it
- [ ] **Planned rescheduling flow:** staff marks *Needs Rescheduling*, Home shows the alert and note, resident picks a new slot, old booking becomes *Rescheduled*
- [ ] **Status updates:** staff changes report and request status, resident sees it after refresh
- [ ] **Account isolation:** Resident B cannot open Resident A’s reports, requests, or slips
- [ ] **Persistence:** restart the Java server, all data is still there
- [ ] **Phone usability:** all five tabs, booking, and report form work on a real phone
- [ ] **Staff-only actions:** a resident cannot call staff endpoints

---

## 🧭 Project Progress

- [x] Browser → Java → SQLite workflows
- [x] Resident, official/admin, SK and BESU sign-in
- [x] Document bookings, appointment slips and collection tracking
- [ ] Rescheduling an existing appointment
- [x] Reports and staff status updates
- [x] Other requests, Account history, and community publications
- [ ] Testing on a phone and defense preparation

---

## ⚠️ Known Limitations

- **Sample content:** Barangay Guide, Jobs, SK Platform, and Transparency use clearly labeled sample data.
- **Demo contacts:** emergency numbers in the demo are fictional and cannot be called.
- **Updates on refresh:** report and appointment statuses update when a page is refreshed or reopened, not instantly.
- **Pre-registered accounts only:** there is no registration, password recovery, or profile editing.
- **Report attachments:** residents can submit one photo or video up to 25 MB per report.
- **Single barangay, local demo:** built for one barangay and a classroom demo. SQLite is not meant for heavy concurrent use.

---

## 🔭 Future Improvements

- Editing tools for BESU job posts and SK programs and posts
- Appointment reminders by SMS or email
- Automatic status refresh or notifications
- Resident registration and password recovery
- Automated tests for the service layer
- HTTPS and a production-ready database for real deployment

---

## 🤝 Project Contributors

<table>
<tr>
<td align="center" width="33%">
<a href="https://github.com/mgl-lgz"><img src="https://github.com/mgl-lgz.png?size=100" width="90" alt="mgl-lgz"></a><br>
<b>@mgl-lgz</b><br>
<sub>Backend and database</sub>
</td>
<td align="center" width="33%">
<a href="https://github.com/butiongiya"><img src="https://github.com/butiongiya.png?size=100" width="90" alt="butiongiya"></a><br>
<b>@butiongiya</b><br>
<sub>UI and Documentation</sub>
</td>
<td align="center" width="33%">
<a href="https://github.com/dnvc0"><img src="https://github.com/dnvc0.png?size=100" width="90" alt="dnvc0"></a><br>
<b>@dnvc0</b><br>
<sub>Staff dashboard and testing</sub>
</td>
</tr>
</table>

Questions or feedback? [Open an issue](../../issues).

---

## 🙏 Acknowledgments

- Citizen-service inspiration from **MyNagaApp**. The resident interface uses artwork exported from the team's Figma file. The Emergency copy button uses the Lucide Copy icon.
- Poppins, Allura, League Spartan, Inter and Poly are bundled with their licenses under `frontend/assets/art/`.

## 📄 License

This is an academic project. Add a license here (for example MIT) once your team agrees.
