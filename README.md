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
| 2 | *Is my appointment still confirmed?* | Current status on Home, with a “Needs Rescheduling” alert |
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
| **Barangay staff** | Publish slots, view bookings, mark appointments for rescheduling, prioritize reports, update statuses | Desktop |

BESU and SK officials are possible future users once editing tools exist. For now their pages use sample content.

---

## ✨ Main Features

### 👤 Citizen website (Phone)

After login, five persistent bottom tabs:

| Tab | What residents can do |
|-----|-----------------------|
| 🏠 **Home** | See the next appointment first (schedule, purpose, status, requirements) or tap **Book an appointment**. Shortcuts to request a service and report a concern. Browse **Barangay Guide**, **Jobs**, **SK Platform**, and **Transparency**. |
| 🚨 **Emergency** | Barangay Hall, Police, Fire Station, Ambulance, and BFP, each with its name and number. Tap-to-call only for verified contacts. |
| 📝 **Report** | One form, six categories, with description, severity, and location or landmark. Receive a reference number and follow status in Report History. |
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

### Project scope

| Level | Item | Notes |
|-------|------|-------|
| ✅ **Must build** | Login with pre-registered demo accounts (2 residents + 1 staff) | No registration or password recovery |
| ✅ **Must build** | Document appointment booking with slot publishing | One resident per slot, enforced in the database |
| ✅ **Must build** | Appointment slip (Home, confirmation, Request History) | Same layout everywhere |
| ✅ **Must build** | Rescheduling flow (“Needs Rescheduling” → new slot) | Staff note shown to resident |
| ✅ **Must build** | Report submission, reference number, staff status updates, Report History | Refresh shows latest status |
| ✅ **Must build** | Report History / Request History with account isolation | Residents see only their own records |
| ✅ **Must build** | Staff dashboard | Slots, bookings, requests, reports |
| 🟡 **Sample content** | Barangay Guide, Jobs, SK Platform, Transparency | Static or seeded data, labeled as sample |
| 🟡 **Sample content** | Emergency contacts | Fictional demo numbers are not callable |
| 🟡 **Simple version** | Facilities, Medical, Transportation requests | Short form, starts as *Pending Review* |
| 🔵 **Stretch** | Photo attachment for reports | After the basic report workflow works |
| 🔵 **Stretch** | BESU and SK editing tools | Possible extension |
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

## 💾 Data Model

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

## 👥 Team Members and Roles

| Name | Role | GitHub |
|------|------|--------|
| Member 1 | Backend and database | [@mgl-lgz](https://github.com/mgl-lgz) |
| Member 2 | UI and Documentation | [@butiongiya](https://github.com/butiongiya) |
| Member 3 | Staff dashboard and testing | [@dnvc0](https://github.com/dnvc0) |

*BS Computer Science · Batangas State University*

---

## ☕ OOP Concepts Demonstrated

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

**You will need**

- JDK (the version your Gradle setup targets)
- A modern browser, ideally on a phone as well as a computer

**Steps**

```bash
# 1. Get the code
git clone https://github.com/mgl-lgz/Bantay-Barangay.git
cd Bantay-Barangay

# 2. Start the server with the Gradle wrapper
./gradlew run          # macOS / Linux
gradlew.bat run        # Windows
```

3. Open `http://localhost:<port>` in your browser.
4. Log in with one of the pre-registered demo accounts (two residents, one staff).

> [!NOTE]
> Confirm the run task, the port number, and the demo logins, then update this section so it matches the project exactly.

**Testing on a phone:** connect your phone and computer to the same Wi-Fi, find your computer's local IP address, then open `http://<your-ip>:<port>` on the phone.

**A 2-minute demo to try first**

1. Log in as Resident A and book a Barangay Clearance.
2. Log in as Resident B and try the same slot. You are asked to pick another time.
3. Log in as staff and mark Resident A's booking **Needs Rescheduling** with a note.
4. Back as Resident A, refresh Home, read the note, and choose a new slot.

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

## ✅ Test and Defense Checklist

- [ ] **Double booking:** two residents book the same slot, only one succeeds, the other is offered another time
- [ ] **Rescheduling:** staff marks *Needs Rescheduling*, Home shows the alert and note, resident picks a new slot, old booking becomes *Rescheduled*
- [ ] **Status updates:** staff changes report and request status, resident sees it after refresh
- [ ] **Account isolation:** Resident B cannot open Resident A’s reports, requests, or slips
- [ ] **Persistence:** restart the Java server, all data is still there
- [ ] **Phone usability:** all five tabs, booking, and report form work on a real phone
- [ ] **Staff-only actions:** a resident cannot call staff endpoints

---

## 🧭 Project Progress

- [ ] Browser → Java → SQLite working together (small first feature)
- [ ] Login and the two kinds of users (resident and staff)
- [ ] Document booking, appointment slip, and rescheduling
- [ ] Reports and staff status updates
- [ ] Other requests, Account history, and sample content pages
- [ ] Testing on a phone and defense preparation

---

## ⚠️ Known Limitations

- **Sample content:** Barangay Guide, Jobs, SK Platform, and Transparency use clearly labeled sample data.
- **Demo contacts:** emergency numbers in the demo are fictional and cannot be called.
- **Updates on refresh:** report and appointment statuses update when a page is refreshed or reopened, not instantly.
- **Pre-registered accounts only:** there is no registration, password recovery, or profile editing.
- **No report photos yet:** photo attachment is designed but not part of the first version.
- **Single barangay, local demo:** built for one barangay and a classroom demo. SQLite is not meant for heavy concurrent use.

---

## 🔭 Future Improvements

- Photo attachments for reports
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

- Citizen-service inspiration from **MyNagaApp**. All screens, wording, icons, and artwork in this project are original.
- Font: [Inter](https://fonts.google.com/specimen/Inter) via Google Fonts.

## 📄 License

This is an academic project. Add a license here (for example MIT) once your team agrees.
