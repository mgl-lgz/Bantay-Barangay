package cachemebaby.example.demo.report;

import cachemebaby.example.demo.account.Account;
import cachemebaby.example.demo.database.SqliteDatabase;
import java.nio.file.Path;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public final class ReportRepository {
    private final SqliteDatabase database;

    public ReportRepository(Path databaseFile) {
        database = new SqliteDatabase(databaseFile, "/db/reports.sql");
    }

    Report save(long residentId, Report.Details details, Report.Attachment attachment) {
        return save(residentId, details, attachment, null);
    }

    Report save(long residentId, Report.Details details, Report.Attachment attachment, UUID submissionKey) {
        String sql = """
                INSERT INTO reports (resident_id, category, severity, description, location,
                                     filed_at, status, media_type, file_reference)
                VALUES (?, ?, ?, ?, ?, ?, 'SUBMITTED', ?, ?) RETURNING *
                """;
        return database.write(connection -> {
            if (submissionKey != null) {
                var previous = SqliteDatabase.query(connection, """
                        SELECT r.* FROM report_submissions s JOIN reports r ON r.report_id=s.report_id
                        WHERE s.resident_id=? AND s.submission_key=?
                        """, this::readReport, residentId, submissionKey.toString());
                if (!previous.isEmpty()) return previous.getFirst();
            }
            var report = SqliteDatabase.query(connection, sql, this::readReport,
                residentId, details.category().name(), details.severity().name(), details.description(),
                details.location(), Report.nowInManila().toString(), attachment.type().name(),
                attachment.fileReference()).getFirst();
            if (submissionKey != null) {
                SqliteDatabase.update(connection, "INSERT INTO report_submissions VALUES(?,?,?)",
                        residentId, submissionKey.toString(), report.reportId());
            }
            return report;
        });
    }

    public List<Report> staffReports(Account admin) {
        if (admin.role() != Account.Role.OFFICIAL_ADMIN) throw new IllegalArgumentException("Admin account required.");
        return database.read(c -> SqliteDatabase.query(c, "SELECT * FROM reports ORDER BY report_id DESC", this::readReport));
    }

    public Optional<Report> find(long id) {
        return database.read(c -> SqliteDatabase.query(c, "SELECT * FROM reports WHERE report_id=?", this::readReport, id))
                .stream().findFirst();
    }

    public List<Report> reportsFor(Account resident) {
        if (resident == null || resident.role() != Account.Role.RESIDENT) {
            throw new IllegalArgumentException("A resident account is required to view report history.");
        }
        String sql = "SELECT * FROM reports WHERE resident_id = ? ORDER BY report_id DESC";
        return database.read(connection ->
                SqliteDatabase.query(connection, sql, this::readReport, resident.accountId()));
    }

    void changeStatus(long reportId, Report.Status expected, Report.Status next) {
        String sql = "UPDATE reports SET status = ? WHERE report_id = ? AND status = ?";
        int changed = database.write(connection ->
                SqliteDatabase.update(connection, sql, next.name(), reportId, expected.name()));
        if (changed == 0) {
            throw new IllegalStateException("The report has changed. Reload it before updating its status.");
        }
    }

    private Report readReport(ResultSet row) throws SQLException {
        var details = new Report.Details(Report.Category.valueOf(row.getString("category")),
                Report.Severity.valueOf(row.getString("severity")), row.getString("description"), row.getString("location"));
        var attachment = new Report.Attachment(Report.MediaType.valueOf(row.getString("media_type")),
                row.getString("file_reference"));
        return new Report(row.getLong("report_id"), row.getLong("resident_id"), details,
                Report.Status.valueOf(row.getString("status")), LocalDateTime.parse(row.getString("filed_at")),
                false, attachment, this);
    }
}
