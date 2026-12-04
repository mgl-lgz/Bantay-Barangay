package cachemebaby.example.demo.request;

import cachemebaby.example.demo.account.Account;
import cachemebaby.example.demo.account.AccountHistory;
import cachemebaby.example.demo.home.AppointmentStatus;
import java.nio.file.Path;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;

import static cachemebaby.example.demo.request.AppointmentSession.AFTERNOON;
import static cachemebaby.example.demo.request.AppointmentSession.MORNING;
import static org.junit.jupiter.api.Assertions.*;

class AppointmentBookingTest {
    private final ZoneId manila = ZoneId.of("Asia/Manila");
    private final LocalDate today = LocalDate.now(manila);
    private final LocalDate date = today.plusDays(1);
    private final Clock clock = Clock.fixed(today.atTime(9, 0).atZone(manila).toInstant(), manila);
    @TempDir Path directory;
    private Path file;
    private AppointmentSchedule schedule;
    private final Account official = new Account(1, "Barangay Official", Account.Role.OFFICIAL_ADMIN);
    private final Account resident = new Account(2, "Ana", Account.Role.RESIDENT);
    private final Request.DocumentType document = Request.DocumentType.FIRST_TIME_JOB_SEEKER_CERTIFICATE;
    private final Request request = Request.forDocument(resident.accountId(), document, "For my first job");

    @BeforeEach
    void openTestDatabase() {
        file = directory.resolve("appointments.db");
        schedule = new AppointmentSchedule(file, clock);
    }

    @Test
    void dateAndSessionAppearOnTheSameSlipInHomeAndHistory() {
        var requirements = new ArrayList<>(List.of("Bring the appointment slip"));
        schedule.setDocumentRequirements(official, document.getLabel(), requirements);
        requirements.clear();
        schedule.openDay(official, date);
        var slip = schedule.book(resident, request, date, MORNING);

        assertEquals(date, slip.date());
        assertEquals("Morning", slip.session().getLabel());
        assertEquals(DocumentAppointment.Status.CONFIRMED, slip.status());
        assertEquals(Request.Status.SUBMITTED, request.status());
        assertEquals(document.getLabel(), slip.documentName());
        assertEquals(request.details(), slip.purpose());
        assertEquals(List.of("Bring the appointment slip"), slip.requirements());
        assertFalse(slip.bookingDetails().orElseThrow().referenceNumber().isBlank());
        assertEquals(slip.bookingDetails(), schedule.book(resident, request, date, MORNING).bookingDetails());
        assertThrows(IllegalStateException.class, () -> schedule.book(resident, request, date, AFTERNOON));
        assertRemaining(date, 99, 100);
        var appointments = schedule.appointmentsFor(resident);
        assertEquals(1, appointments.size());
        assertEquals(slip.bookingDetails(), new AppointmentStatus(resident, appointments).nextAppointment().orElseThrow().bookingDetails());
        assertEquals(appointments, new AccountHistory(resident, List.of(request), List.of(), appointments).appointmentSlips());
    }

    @Test
    void onlyOfficialsCanOpenOrCloseDatesAndClosingPreservesExistingBookings() {
        assertTrue(schedule.availableDates().isEmpty());
        assertRemaining(date, 0, 0);
        assertThrows(IllegalStateException.class, () -> schedule.book(resident, request, date, MORNING));
        assertThrows(IllegalArgumentException.class, () -> schedule.openDay(official, today.minusDays(1)));
        for (var role : List.of(Account.Role.RESIDENT, Account.Role.BESU, Account.Role.SK)) {
            var actor = new Account(5, "Other", role);
            assertThrows(IllegalArgumentException.class, () -> schedule.openDay(actor, date));
            assertThrows(IllegalArgumentException.class, () -> schedule.closeDay(actor, date));
        }
        schedule.openDay(official, date.plusDays(1));
        schedule.openDay(official, date);
        assertEquals(List.of(date, date.plusDays(1)), schedule.availableDates());
        var slip = schedule.book(resident, request, date, AFTERNOON);
        schedule.openDay(official, date);
        assertRemaining(date, 100, 99);
        schedule.closeDay(official, date);
        assertRemaining(date, 0, 0);
        assertEquals(List.of(date.plusDays(1)), schedule.availableDates());
        assertThrows(IllegalStateException.class, () -> bookNew(date, MORNING, 4));
        assertEquals(slip.bookingDetails(), schedule.book(resident, request, date, AFTERNOON).bookingDetails());
        schedule.openDay(official, date);
        assertRemaining(date, 100, 99);
        assertRemaining(date.plusDays(1), 100, 100);
    }

    @Test
    void allDocumentTypesShareOneHundredPlacesPerSessionAndDate() {
        schedule.openDay(official, date);
        schedule.openDay(official, date.plusDays(1));
        var references = new java.util.HashSet<String>();
        for (int i = 0; i < 100; i++) {
            references.add(bookNew(date, MORNING, i).bookingDetails().orElseThrow().referenceNumber());
        }
        assertRemaining(date, 0, 100);
        assertTrue(schedule.availableDates().contains(date));
        assertThrows(IllegalStateException.class, () -> bookNew(date, MORNING, 100));
        for (int i = 0; i < 100; i++) {
            references.add(bookNew(date, AFTERNOON, i).bookingDetails().orElseThrow().referenceNumber());
        }
        assertEquals(200, references.size());
        assertThrows(IllegalStateException.class, () -> bookNew(date, AFTERNOON, 100));
        assertRemaining(date, 0, 0);
        assertEquals(List.of(date.plusDays(1)), schedule.availableDates());
        assertRemaining(date.plusDays(1), 100, 100);
    }

    @Test
    void onlyOneOfTwoSimultaneousBookingsGetsTheLastPlace() throws Exception {
        schedule.openDay(official, date);
        for (int i = 0; i < 99; i++) bookNew(date, MORNING, i);
        var separateSchedule = new AppointmentSchedule(file, clock);
        var ready = new CyclicBarrier(2);
        try (var pool = Executors.newFixedThreadPool(2)) {
            var first = pool.submit(() -> tryLastPlace(schedule, ready, 100));
            var second = pool.submit(() -> tryLastPlace(separateSchedule, ready, 101));
            assertNotEquals(first.get(5, TimeUnit.SECONDS), second.get(5, TimeUnit.SECONDS));
        }
        assertRemaining(date, 0, 100);
    }

    @Test
    void invalidRequestsNeverConsumePlacesAndOlderDocumentRequestsCanStillBook() {
        schedule.openDay(official, date);
        var other = new Account(3, "Ben", Account.Role.RESIDENT);
        assertThrows(IllegalArgumentException.class, () -> schedule.book(other, request, date, MORNING));
        assertThrows(IllegalArgumentException.class, () -> schedule.book(official, request, date, MORNING));
        var medical = new Request(resident.accountId(), Request.Category.MEDICAL_ASSISTANCE, "Medical aid");
        assertThrows(IllegalArgumentException.class, () -> schedule.book(resident, medical, date, MORNING));
        assertThrows(IllegalArgumentException.class, () -> schedule.book(resident, request, "Wrong document", date, MORNING));
        assertRemaining(date, 100, 100);
        var custom = new Request(resident.accountId(), Request.Category.DOCUMENT, "For school");
        var slip = schedule.book(resident, custom, "Local certificate", date, AFTERNOON);
        assertEquals("Local certificate", slip.documentName());
        assertEquals("Afternoon", slip.session().getLabel());
        var reloaded = new AppointmentSchedule(file, clock).appointmentsFor(resident).getFirst();
        assertInstanceOf(DocumentRequest.class, reloaded.request());
        assertTrue(reloaded.request().documentType().isEmpty());
        assertEquals("Local certificate", reloaded.documentName());
        assertTrue(schedule.appointmentsFor(other).isEmpty());
        assertRemaining(date, 100, 99);
    }

    @Test
    void morningExpiresAtNoonInManilaEvenWhenTheClockUsesUtc() {
        var noon = Clock.fixed(today.atTime(12, 0).atZone(manila).toInstant(), ZoneId.of("UTC"));
        var sameDay = new AppointmentSchedule(file, noon);
        sameDay.openDay(official, today);
        assertEquals(List.of(new AppointmentSchedule.SessionAvailability(MORNING, 0),
                new AppointmentSchedule.SessionAvailability(AFTERNOON, 100)), sameDay.sessionsFor(today));
        assertThrows(IllegalStateException.class, () -> sameDay.book(resident, request, today, MORNING));
        assertEquals(AFTERNOON, sameDay.book(resident, request, today, AFTERNOON).session());
    }

    private void assertRemaining(LocalDate day, int morningPlaces, int afternoonPlaces) {
        assertEquals(List.of(new AppointmentSchedule.SessionAvailability(MORNING, morningPlaces),
                new AppointmentSchedule.SessionAvailability(AFTERNOON, afternoonPlaces)), schedule.sessionsFor(day));
    }

    private DocumentAppointment bookNew(LocalDate day, AppointmentSession session, int i) {
        var actor = new Account(1000 + i, "Resident " + i, Account.Role.RESIDENT);
        var types = Request.DocumentType.values();
        var application = Request.forDocument(actor.accountId(), types[i % types.length], "For work");
        if (application.documentType().orElseThrow() == Request.DocumentType.OTHER) {
            return schedule.book(actor, application, "Local certificate", day, session);
        }
        return schedule.book(actor, application, day, session);
    }

    @Test
    void otherUsesSpecifiedNameAndHistoryKeepsDeclineReason() {
        schedule.openDay(official, date);
        var custom = Request.forDocument(resident.accountId(), Request.DocumentType.OTHER, "For school");
        assertThrows(IllegalArgumentException.class, () -> schedule.book(resident, custom, date, MORNING));
        assertThrows(IllegalArgumentException.class, () -> schedule.book(resident, custom, "  ", date, MORNING));
        var slip = schedule.book(resident, custom, "  Local certificate  ", date, MORNING);
        assertThrows(IllegalArgumentException.class, () -> custom.changeStatusTo(resident, Request.Status.DECLINED, "Incomplete"));
        assertThrows(IllegalArgumentException.class, () -> custom.changeStatusTo(official, Request.Status.DECLINED, " "));
        assertEquals(Request.Status.SUBMITTED, slip.requestStatus());
        custom.changeStatusTo(official, Request.Status.DECLINED, "  Missing school endorsement.  ");

        var appointments = new AppointmentSchedule(file, clock).appointmentsFor(resident);
        var saved = appointments.getFirst();
        assertInstanceOf(DocumentRequest.class, saved.request());
        assertEquals(Request.DocumentType.OTHER, saved.request().documentType().orElseThrow());
        assertEquals("Local certificate", saved.documentName());
        assertEquals(DocumentAppointment.Status.DECLINED, saved.status());
        assertEquals("Missing school endorsement.", saved.staffNote());
        assertTrue(new AppointmentStatus(resident, appointments).nextAppointment().isEmpty());
        var entry = new AccountHistory(resident, List.of(saved.request()), List.of(), appointments).requests().getFirst();
        assertEquals(Request.Status.DECLINED, entry.status());
        assertEquals("Missing school endorsement.", entry.declineReason().orElseThrow());
        assertThrows(IllegalArgumentException.class, () -> saved.request().changeStatusTo(official, Request.Status.APPROVED));
    }

    @Test
    void claimedDocumentStaysInHistoryAndHomeShowsNextActiveVisit() {
        schedule.openDay(official, date);
        var morning = schedule.book(resident, request, date, MORNING);
        request.changeStatusTo(official, Request.Status.APPROVED);
        assertEquals(DocumentAppointment.Status.CONFIRMED, morning.status());
        assertThrows(IllegalArgumentException.class, () -> request.changeStatusTo(official, Request.Status.DECLINED, "Late"));
        request.changeStatusTo(official, Request.Status.COMPLETE);
        var reopened = new AppointmentSchedule(file, clock);
        var visits = reopened.appointmentsFor(resident);
        assertEquals(DocumentAppointment.Status.CLAIMED, visits.getFirst().status());
        assertTrue(new AppointmentStatus(resident, visits).requestPrompt().isPresent());
        var afternoon = reopened.book(resident, Request.forDocument(resident.accountId(), document, "Second copy"), date, AFTERNOON);
        var home = new AppointmentStatus(resident, reopened.appointmentsFor(resident));
        assertEquals(afternoon.bookingDetails(), home.nextAppointment().orElseThrow().bookingDetails());
    }

    @Test
    void upgradePreservesOldOtherSlipsChecklistsAndBookingNumbers() throws SQLException {
        Path legacyFile = directory.resolve("older.db");
        try (var connection = DriverManager.getConnection("jdbc:sqlite:" + legacyFile);
             var statement = connection.createStatement()) {
            statement.executeUpdate("""
                    CREATE TABLE appointment_days (appointment_date TEXT PRIMARY KEY, is_open INTEGER, official_name TEXT);
                    CREATE TABLE bookings (
                        booking_id INTEGER PRIMARY KEY AUTOINCREMENT, request_id TEXT NOT NULL UNIQUE,
                        resident_id INTEGER NOT NULL, document_type TEXT, document_name TEXT NOT NULL, purpose TEXT NOT NULL,
                        request_status TEXT NOT NULL CHECK(request_status IN ('SUBMITTED','APPROVED','COMPLETE')),
                        appointment_date TEXT NOT NULL REFERENCES appointment_days(appointment_date),
                        session TEXT NOT NULL, official_name TEXT NOT NULL, booking_year INTEGER NOT NULL);
                    CREATE TABLE booking_requirements (booking_id INTEGER REFERENCES bookings(booking_id),
                        position INTEGER, item TEXT, PRIMARY KEY(booking_id, position));
                    INSERT INTO appointment_days VALUES ('2020-02-03', 0, 'Original official');
                    INSERT INTO bookings VALUES (7,'a7f5aab5-af9f-4706-b860-ba6d5b60d3d9',2,'OTHER','Other',
                        'For school','SUBMITTED','2020-02-03','MORNING','Original official',2020);
                    INSERT INTO booking_requirements VALUES (7,0,'School endorsement');
                    UPDATE sqlite_sequence SET seq = 10 WHERE name = 'bookings';
                    """);
        }
        var upgraded = new AppointmentSchedule(legacyFile, clock);
        var oldSlip = upgraded.appointmentsFor(resident).getFirst();
        assertEquals("Other", oldSlip.documentName());
        assertEquals(List.of("School endorsement"), oldSlip.requirements());
        assertEquals("BB-2020-0007", oldSlip.bookingDetails().orElseThrow().referenceNumber());
        assertEquals(oldSlip.bookingDetails(), upgraded.book(resident, oldSlip.request(), oldSlip.date(), MORNING).bookingDetails());
        oldSlip.request().changeStatusTo(official, Request.Status.DECLINED, "Missing endorsement");
        upgraded.openDay(official, date);
        var fresh = upgraded.book(resident, request, date, AFTERNOON);
        assertTrue(fresh.bookingDetails().orElseThrow().referenceNumber().endsWith("-0011"));
        try (var connection = DriverManager.getConnection("jdbc:sqlite:" + legacyFile);
             var statement = connection.createStatement()) {
            assertThrows(SQLException.class, () -> statement.executeUpdate("UPDATE bookings SET decline_reason = NULL WHERE booking_id = 7"));
            try (var violations = statement.executeQuery("PRAGMA foreign_key_check")) {
                assertFalse(violations.next());
            }
        }
    }

    @Test
    void reopeningTheFileRestoresTheSlipStatusRequirementsAndClosedDay() {
        schedule.openDay(official, date);
        schedule.setDocumentRequirements(official, document.getLabel(), List.of("Original checklist"));
        var original = schedule.book(resident, request, date, MORNING);
        schedule.setDocumentRequirements(official, document.getLabel(), List.of("New checklist"));
        request.changeStatusTo(official, Request.Status.APPROVED);
        schedule.closeDay(official, date);

        var reopened = new AppointmentSchedule(file, clock);
        assertTrue(reopened.availableDates().isEmpty());
        var saved = reopened.appointmentsFor(resident).getFirst();
        assertEquals(original.bookingDetails(), saved.bookingDetails());
        assertEquals(request.requestId(), saved.request().requestId());
        assertEquals(Request.Status.APPROVED, saved.requestStatus());
        assertEquals(List.of("Original checklist"), saved.requirements());
        assertEquals(saved.bookingDetails(), reopened.book(resident, saved.request(), date, MORNING).bookingDetails());
        saved.request().changeStatusTo(official, Request.Status.COMPLETE);
        assertEquals(Request.Status.COMPLETE, original.requestStatus());
        reopened.openDay(official, date);
        var next = reopened.book(resident, Request.forDocument(resident.accountId(), document, "Another visit"), date, MORNING);
        assertEquals(List.of("New checklist"), next.requirements());
        assertNotEquals(saved.bookingDetails().orElseThrow().referenceNumber(), next.bookingDetails().orElseThrow().referenceNumber());
        assertRemaining(date, 98, 100);
    }

    @Test
    void databaseRejectsAnExtraInsertEvenOutsideTheJavaBookingMethod() throws SQLException {
        schedule.openDay(official, date);
        for (int i = 0; i < 100; i++) bookNew(date, MORNING, i);
        bookNew(date, AFTERNOON, 101);
        try (var connection = DriverManager.getConnection("jdbc:sqlite:" + file);
             var statement = connection.createStatement()) {
            var error = assertThrows(SQLException.class, () -> statement.executeUpdate("""
                    INSERT INTO bookings (request_id, resident_id, document_type, document_name, purpose,
                        request_status, appointment_date, session, official_name, booking_year)
                    SELECT 'extra', resident_id, document_type, document_name, purpose,
                        request_status, appointment_date, session, official_name, booking_year FROM bookings WHERE session = 'MORNING' LIMIT 1
                    """));
            assertTrue(error.getMessage().contains("Session is full"));
            var move = assertThrows(SQLException.class, () -> statement.executeUpdate(
                    "UPDATE bookings SET session = 'MORNING' WHERE session = 'AFTERNOON'"));
            assertTrue(move.getMessage().contains("Session is full"));
        }
        assertRemaining(date, 0, 99);
    }

    private boolean tryLastPlace(AppointmentSchedule instance, CyclicBarrier ready, int i) throws Exception {
        var actor = new Account(1000 + i, "Resident " + i, Account.Role.RESIDENT);
        var application = Request.forDocument(actor.accountId(), document, "For work");
        ready.await(5, TimeUnit.SECONDS);
        try {
            instance.book(actor, application, date, MORNING);
            return true;
        } catch (IllegalStateException full) {
            assertTrue(full.getMessage().contains("session is unavailable"), full.toString());
            return false;
        }
    }
}
