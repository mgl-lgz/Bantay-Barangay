package cachemebaby.example.demo.request;

import cachemebaby.example.demo.account.Account;
import cachemebaby.example.demo.database.SqliteDatabase;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

import static cachemebaby.example.demo.database.SqliteDatabase.query;
import static cachemebaby.example.demo.database.SqliteDatabase.update;

final class AppointmentRepository {
    record DayCounts(LocalDate date, int morning, int afternoon) {
        int remaining(AppointmentSession session, LocalDateTime now) {
            if (!now.isBefore(session.endsOn(date))) {
                return 0;
            }
            int booked = session == AppointmentSession.MORNING ? morning : afternoon;
            return AppointmentSchedule.SESSION_CAPACITY - booked;
        }
    }

    private static final String OPEN_DAY_COUNTS = """
            SELECT d.appointment_date,
                   count(CASE WHEN b.session = 'MORNING' THEN 1 END) AS morning,
                   count(CASE WHEN b.session = 'AFTERNOON' THEN 1 END) AS afternoon
            FROM appointment_days d LEFT JOIN bookings b ON b.appointment_date = d.appointment_date
            WHERE d.is_open = 1 AND d.appointment_date
            """;

    private final SqliteDatabase database;

    AppointmentRepository(Path file) {
        database = new SqliteDatabase(file, "/db/appointments.sql");
        database.write(connection -> {
            var reasonColumn = query(connection, "SELECT name FROM pragma_table_info('bookings') WHERE name = 'decline_reason'",
                    row -> row.getString(1));
            if (reasonColumn.isEmpty()) {
                migrateBookingDecisions(connection);
            }
            return null;
        });
    }

    // SQLite needs a new table to extend the original three-status CHECK constraint.
    private static void migrateBookingDecisions(Connection connection) throws SQLException {
        update(connection, "ALTER TABLE booking_requirements RENAME TO previous_booking_requirements");
        update(connection, "ALTER TABLE bookings RENAME TO previous_bookings");
        SqliteDatabase.runScript(connection, "/db/appointments.sql");
        SqliteDatabase.runScript(connection, "/db/restore-bookings.sql");
        // Reinstall the indexes and capacity triggers after the old tables have been removed.
        SqliteDatabase.runScript(connection, "/db/appointments.sql");
    }

    void openDay(Account official, LocalDate date) {
        database.write(c -> update(c, """
                INSERT INTO appointment_days(appointment_date, is_open, official_name) VALUES (?, 1, ?)
                ON CONFLICT(appointment_date) DO UPDATE SET is_open = 1, official_name = excluded.official_name
                WHERE appointment_days.is_open = 0
                """, date.toString(), official.fullName()));
    }

    void closeDay(LocalDate date) {
        database.write(c -> update(c, "UPDATE appointment_days SET is_open = 0 WHERE appointment_date = ?", date.toString()));
    }

    void setRequirements(String name, List<String> items) {
        String key = name.toLowerCase(Locale.ROOT);
        database.write(c -> {
            update(c, "DELETE FROM document_requirements WHERE document_key = ?", key);
            for (int i = 0; i < items.size(); i++) {
                update(c, "INSERT INTO document_requirements(document_key, position, item) VALUES (?, ?, ?)", key, i, items.get(i));
            }
            return null;
        });
    }

    List<DayCounts> openDaysFrom(LocalDate date) {
        return database.read(c -> query(c, OPEN_DAY_COUNTS + ">= ? GROUP BY d.appointment_date ORDER BY d.appointment_date",
                AppointmentRepository::dayCounts, date.toString()));
    }

    List<DayCounts> openDayCounts(LocalDate date) {
        return database.read(c -> query(c, OPEN_DAY_COUNTS + "= ? GROUP BY d.appointment_date",
                AppointmentRepository::dayCounts, date.toString()));
    }

    private static DayCounts dayCounts(ResultSet row) throws SQLException {
        return new DayCounts(LocalDate.parse(row.getString("appointment_date")), row.getInt("morning"), row.getInt("afternoon"));
    }

    DocumentAppointment book(Request request, String name, LocalDate date, AppointmentSession session, Clock clock) {
        return database.write(c -> {
            String requestId = request.requestId().toString();
            var earlier = query(c, "SELECT * FROM bookings WHERE request_id = ? AND resident_id = ?",
                    row -> readSlip(c, row, request), requestId, request.residentId());
            if (!earlier.isEmpty()) {
                DocumentAppointment slip = earlier.getFirst();
                if (slip.date().equals(date) && slip.session() == session && slip.documentName().equalsIgnoreCase(name)) {
                    return slip;
                }
                throw new IllegalStateException("This request already has a confirmed appointment.");
            }

            if (request.documentType().orElse(null) == Request.DocumentType.OTHER
                    && name.equalsIgnoreCase(Request.DocumentType.OTHER.getLabel())) {
                throw new IllegalArgumentException("For Other, specify the name of the document.");
            }
            Request.Status status = request.status();
            if (status == Request.Status.COMPLETE || status == Request.Status.DECLINED) {
                throw new IllegalStateException("A closed request cannot be booked.");
            }

            LocalDateTime now = LocalDateTime.now(clock);
            var eligibleDay = query(c, """
                    SELECT official_name FROM appointment_days WHERE appointment_date = ? AND is_open = 1
                    AND (SELECT count(*) FROM bookings WHERE appointment_date = ? AND session = ?) < ?
                    """, row -> row.getString(1), date.toString(), date.toString(), session.name(), AppointmentSchedule.SESSION_CAPACITY);
            if (eligibleDay.isEmpty() || !now.isBefore(session.endsOn(date))) {
                throw new IllegalStateException("That session is unavailable. Please choose another session or date.");
            }

            update(c, """
                    INSERT INTO bookings(request_id, resident_id, document_type, document_name, purpose, request_status,
                                         appointment_date, session, official_name, booking_year)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """, requestId, request.residentId(), request.documentType().map(Enum::name).orElse(null), name,
                    request.details(), status.name(), date.toString(), session.name(), eligibleDay.getFirst(), now.getYear());
            update(c, """
                    INSERT INTO booking_requirements(booking_id, position, item)
                    SELECT b.booking_id, r.position, r.item FROM bookings b CROSS JOIN document_requirements r
                    WHERE b.request_id = ? AND r.document_key = ?
                    """, requestId, name.toLowerCase(Locale.ROOT));
            return query(c, "SELECT * FROM bookings WHERE request_id = ?", row -> readSlip(c, row, request), requestId).getFirst();
        });
    }

    List<DocumentAppointment> appointmentsFor(long residentId) {
        return database.read(c -> query(c, """
                SELECT * FROM bookings WHERE resident_id = ?
                ORDER BY appointment_date, CASE session WHEN 'MORNING' THEN 0 ELSE 1 END, booking_id
                """, row -> readSlip(c, row, null), residentId));
    }

    List<DocumentAppointment> allAppointments() {
        return database.read(c -> query(c, "SELECT * FROM bookings ORDER BY appointment_date DESC, session, booking_id",
                row -> readSlip(c, row, null)));
    }

    DocumentAppointment byRequest(UUID id) {
        return database.read(c -> query(c, "SELECT * FROM bookings WHERE request_id = ?",
                row -> readSlip(c, row, null), id.toString())).stream().findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found."));
    }

    private DocumentAppointment readSlip(Connection c, ResultSet row, Request request) throws SQLException {
        long id = row.getLong("booking_id");
        if (request == null) {
            String type = row.getString("document_type");
            request = new Request(UUID.fromString(row.getString("request_id")), row.getLong("resident_id"),
                    Request.Category.DOCUMENT, row.getString("purpose"), type == null ? null : Request.DocumentType.valueOf(type),
                    readDecision(row));
            request.storedIn(this);
        }
        var items = query(c, "SELECT item FROM booking_requirements WHERE booking_id = ? ORDER BY position",
                item -> item.getString(1), id);
        String reference = String.format(Locale.ROOT, "BB-%d-%04d", row.getInt("booking_year"), id);
        return new DocumentAppointment(request, row.getString("document_name"), LocalDate.parse(row.getString("appointment_date")),
                AppointmentSession.valueOf(row.getString("session")), items, row.getString("official_name"), reference);
    }

    private static Request.Decision readDecision(ResultSet row) throws SQLException {
        return new Request.Decision(Request.Status.valueOf(row.getString("request_status")),
                Optional.ofNullable(row.getString("decline_reason")));
    }

    Request.Decision requestDecision(UUID requestId) {
        return database.read(c -> query(c, "SELECT request_status, decline_reason FROM bookings WHERE request_id = ?",
                AppointmentRepository::readDecision, requestId.toString()).getFirst());
    }

    void changeRequestStatus(UUID requestId, Request.Status current, Request.Decision updated) {
        int changed = database.write(c -> update(c, """
                UPDATE bookings SET request_status = ?, decline_reason = ?
                WHERE request_id = ? AND request_status = ?
                """, updated.status().name(), updated.declineReason().orElse(null), requestId.toString(), current.name()));
        if (changed == 0) {
            throw new IllegalStateException("The request status has changed. Refresh and try again.");
        }
    }
}
