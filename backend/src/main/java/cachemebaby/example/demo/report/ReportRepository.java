package cachemebaby.example.demo.report;

import cachemebaby.example.demo.account.Account;
import cachemebaby.example.demo.database.SqliteDatabase;
import java.nio.file.Path;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public final class ReportRepository {
    private final SqliteDatabase database;

    public ReportRepository(Path databaseFile) {
        database = new SqliteDatabase(databaseFile, "/db/reports.sql");
    }

    Report save(long residentId, Report.Details details, Report.Attachment attachment) {
        String sql = """
                INSERT INTO reports (resident_id, category, severity, description, location,
                                     filed_at, status, media_type, file_reference)
                VALUES (?, ?, ?, ?, ?, ?, 'SUBMITTED', ?, ?) RETURNING *
                """;
        return database.write(connection -> SqliteDatabase.query(connection, sql, this::readReport,
                residentId, details.category().name(), details.severity().name(), details.description(),
                details.location(), Report.nowInManila().toString(), attachment.type().name(),
                attachment.fileReference()).getFirst());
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
