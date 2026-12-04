package cachemebaby.example.demo.request;

import static cachemebaby.example.demo.database.SqliteDatabase.query;
import static cachemebaby.example.demo.database.SqliteDatabase.update;

import cachemebaby.example.demo.account.Account;
import cachemebaby.example.demo.database.SqliteDatabase;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.nio.file.Path;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ServiceRequestRepository {
    private final SqliteDatabase db;

    public ServiceRequestRepository(@Value("${bantay.appointments.database}") String file) {
        db = new SqliteDatabase(Path.of(file), "/db/services.sql");
    }

    public record Entry(Request request, String submittedAt) {}

    public void submit(Account resident, Request request) {
        if (resident.role() != Account.Role.RESIDENT
                || request.residentId() != resident.accountId()
                || request.category() == Request.Category.DOCUMENT) {
            throw new IllegalArgumentException("Choose a resident service request.");
        }
        db.write(
                c -> {
                    String id = request.requestId().toString();
                    if (update(
                                    c,
                                    """
                                    INSERT INTO service_requests(request_id,resident_id,category,details,status)
                                    VALUES(?,?,?,?,'SUBMITTED') ON CONFLICT(request_id) DO NOTHING
                                    """,
                                    id,
                                    resident.accountId(),
                                    request.category().name(),
                                    request.details())
                            == 0) {
                        var existing =
                                query(
                                        c,
                                        "SELECT * FROM service_requests WHERE request_id=? AND"
                                            + " resident_id=?",
                                        this::entry,
                                        id,
                                        resident.accountId());
                        if (existing.isEmpty()
                                || existing.getFirst().request().category() != request.category()
                                || !existing.getFirst()
                                        .request()
                                        .details()
                                        .equals(request.details())) {
                            throw new IllegalArgumentException(
                                    "This form was already used. Open a new request.");
                        }
                    }
                    return null;
                });
    }

    public List<Entry> forResident(Account resident) {
        return db.read(
                c ->
                        query(
                                c,
                                "SELECT * FROM service_requests WHERE resident_id=? ORDER BY rowid"
                                    + " DESC",
                                this::entry,
                                resident.accountId()));
    }

    public List<Entry> forAdmin(Account admin) {
        if (admin.role() != Account.Role.OFFICIAL_ADMIN)
            throw new IllegalArgumentException("Admin account required.");
        return db.read(
                c -> query(c, "SELECT * FROM service_requests ORDER BY rowid DESC", this::entry));
    }

    public void decide(Account admin, UUID id, Request.Status next, String reason) {
        db.write(
                c -> {
                    var record =
                            query(
                                            c,
                                            "SELECT * FROM service_requests WHERE request_id=?",
                                            this::entry,
                                            id.toString())
                                    .stream()
                                    .findFirst()
                                    .orElseThrow(
                                            () ->
                                                    new IllegalArgumentException(
                                                            "Request not found."));
                    var request = record.request();
                    request.changeStatusTo(admin, next, reason);
                    return update(
                            c,
                            "UPDATE service_requests SET status=?, decline_reason=? WHERE"
                                + " request_id=?",
                            next.name(),
                            request.decision().declineReason().orElse(null),
                            id.toString());
                });
    }

    private Entry entry(ResultSet row) throws SQLException {
        var decision =
                new Request.Decision(
                        Request.Status.valueOf(row.getString("status")),
                        Optional.ofNullable(row.getString("decline_reason")));
        var request =
                ServiceRequest.forCategory(
                        UUID.fromString(row.getString("request_id")),
                        row.getLong("resident_id"),
                        Request.Category.valueOf(row.getString("category")),
                        null,
                        row.getString("details"),
                        decision);
        return new Entry(request, row.getString("submitted_at"));
    }
}
