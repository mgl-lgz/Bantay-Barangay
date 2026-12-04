package cachemebaby.example.demo.home;

import static cachemebaby.example.demo.database.SqliteDatabase.query;
import static cachemebaby.example.demo.database.SqliteDatabase.update;

import cachemebaby.example.demo.account.Account;
import cachemebaby.example.demo.database.SqliteDatabase;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Repository
public class CommunityRepository {
    public static final ZoneId MANILA = ZoneId.of("Asia/Manila");

    public enum Kind {
        ACTIVITY,
        JOB,
        PROJECT,
        BUDGET,
        FINANCE
    }

    public record Notice(
            long id,
            String category,
            String title,
            String summary,
            String details,
            LocalDate date,
            boolean sample) {}

    public record Post(
            long id,
            long publisher,
            Kind kind,
            String title,
            String details,
            String location,
            LocalDateTime starts,
            LocalDateTime ends,
            String phase,
            String amount,
            String period,
            boolean open,
            String sampleArt) {
        public boolean accepting() {
            return open && (ends == null || !LocalDateTime.now(MANILA).isAfter(ends));
        }

        public String activityStatus() {
            var now = LocalDateTime.now(MANILA);
            if (now.isBefore(starts)) return "Upcoming";
            return now.isBefore(ends) ? "Ongoing" : "Finished";
        }
    }

    public record Application(
            long jobId, String job, long residentId, String resident, String note, String status) {}

    public record Suggestion(String resident, String message) {}

    private final SqliteDatabase db;

    public CommunityRepository(@Value("${bantay.appointments.database}") String file) {
        db = new SqliteDatabase(Path.of(file), "/db/community.sql");
    }

    public void addSamples() {
        db.runScript("/db/sample-community.sql");
    }

    public List<Notice> notices() {
        return db.read(
                c ->
                        query(
                                c,
                                "SELECT * FROM home_announcements WHERE posted_on<=? ORDER BY"
                                    + " posted_on DESC,id DESC",
                                r ->
                                        new Notice(
                                                r.getLong("id"),
                                                r.getString("category"),
                                                r.getString("title"),
                                                r.getString("summary"),
                                                r.getString("details"),
                                                LocalDate.parse(r.getString("posted_on")),
                                                r.getBoolean("is_sample")),
                                LocalDate.now(MANILA).toString()));
    }

    public void announce(Account admin, UUID key, String title, String summary, String details) {
        requireRole(admin, Account.Role.OFFICIAL_ADMIN);
        db.write(
                c -> {
                    if (first(c, admin, key, "notice"))
                        update(
                                c,
                                """
                                INSERT INTO home_announcements(category,title,summary,details,posted_on)
                                VALUES('Public notice',?,?,?,?)
                                """,
                                text(title, 120),
                                text(summary, 240),
                                text(details, 4000),
                                LocalDate.now(MANILA).toString());
                    return null;
                });
    }

    public List<Post> posts(Kind kind) {
        return db.read(
                c ->
                        query(
                                c,
                                "SELECT * FROM community_posts WHERE kind=? ORDER BY published_at"
                                    + " DESC,id DESC",
                                this::post,
                                kind.name()));
    }

    public record SearchHit(String title, String section, String path) {}

    public List<SearchHit> search(String queryText) {
        String term = queryText.strip();
        if (term.isEmpty() || term.length() > 120) return List.of();
        String sql =
                """
                SELECT id, kind, title FROM community_posts
                WHERE instr(lower(title || ' ' || details || ' ' || location || ' ' || period), lower(?)) > 0
                AND (kind NOT IN ('JOB', 'ACTIVITY') OR ends_at >= ?)
                AND (kind <> 'JOB' OR is_open = 1)
                ORDER BY published_at DESC, id DESC LIMIT 20
                """;
        return db.read(
                connection ->
                        query(
                                connection,
                                sql,
                                row -> {
                                    long id = row.getLong("id");
                                    String title = row.getString("title");
                                    return switch (Kind.valueOf(row.getString("kind"))) {
                                        case JOB ->
                                                new SearchHit(
                                                        title, "Jobs", "/resident/jobs#post-" + id);
                                        case ACTIVITY ->
                                                new SearchHit(
                                                        title,
                                                        "SK Platform",
                                                        "/resident/sk#post-" + id);
                                        default ->
                                                new SearchHit(
                                                        title,
                                                        "Transparency",
                                                        "/resident/transparency#post-" + id);
                                    };
                                },
                                term,
                                LocalDateTime.now(MANILA).toString()));
    }

    public void activity(
            Account officer,
            UUID key,
            String title,
            String details,
            String place,
            LocalDateTime start,
            LocalDateTime end) {
        var activity = new SkActivity(officer, title, start, end);
        publish(
                officer,
                key,
                Kind.ACTIVITY,
                activity.title(),
                details,
                text(place, 200),
                start,
                end,
                "",
                "",
                "");
    }

    public void job(
            Account coordinator,
            UUID key,
            String title,
            String details,
            String place,
            LocalDate deadline) {
        var job = new JobOpening(coordinator, title, details);
        if (deadline.isBefore(LocalDate.now(MANILA)))
            throw new IllegalArgumentException("Choose today or a later deadline.");
        publish(
                coordinator,
                key,
                Kind.JOB,
                job.title(),
                job.description(),
                text(place, 200),
                null,
                deadline.atTime(23, 59, 59),
                "",
                "",
                "");
    }

    public static final List<String> PHASES = List.of("Incoming", "Ongoing", "Done");

    public void transparency(
            Account admin,
            UUID key,
            Kind kind,
            String title,
            String details,
            String phase,
            String amount,
            String period) {
        requireRole(admin, Account.Role.OFFICIAL_ADMIN);
        if (kind == Kind.PROJECT) {
            if (!PHASES.contains(phase))
                throw new IllegalArgumentException("Choose the project status.");
            publish(admin, key, kind, title, details, "", null, null, phase, "", "");
            return;
        }
        if (kind != Kind.BUDGET && kind != Kind.FINANCE)
            throw new IllegalArgumentException("Choose a transparency section.");
        try {
            var pesos = new BigDecimal(amount);
            if (pesos.signum() < 0
                    || pesos.scale() > 2
                    || pesos.precision() > 15
                    || pesos.scale() < 0) {
                throw new NumberFormatException();
            }
            publish(
                    admin,
                    key,
                    kind,
                    title,
                    details,
                    "",
                    null,
                    null,
                    "",
                    pesos.setScale(2).toPlainString(),
                    text(period, 80));
        } catch (NumberFormatException invalid) {
            throw new IllegalArgumentException(
                    "Enter a nonnegative peso amount with up to two decimal places.");
        }
    }

    public void projectStatus(Account admin, long id, String phase) {
        requireRole(admin, Account.Role.OFFICIAL_ADMIN);
        if (!PHASES.contains(phase))
            throw new IllegalArgumentException("Choose the project status.");
        int changed =
                db.write(
                        c ->
                                update(
                                        c,
                                        "UPDATE community_posts SET phase=? WHERE id=? AND"
                                            + " kind='PROJECT'",
                                        phase,
                                        id));
        if (changed == 0) throw new IllegalArgumentException("Project not found.");
    }

    private void publish(
            Account author,
            UUID key,
            Kind kind,
            String title,
            String details,
            String location,
            LocalDateTime start,
            LocalDateTime end,
            String phase,
            String amount,
            String period) {
        db.write(
                c -> {
                    if (first(c, author, key, kind.name()))
                        update(
                                c,
                                """
                                INSERT INTO community_posts(publisher_id,kind,title,details,location,starts_at,ends_at,phase,amount,period)
                                VALUES(?,?,?,?,?,?,?,?,?,?)
                                """,
                                author.accountId(),
                                kind.name(),
                                text(title, 120),
                                text(details, 4000),
                                location,
                                start == null ? null : start.toString(),
                                end == null ? null : end.toString(),
                                phase,
                                amount,
                                period);
                    return null;
                });
    }

    public void apply(Account resident, long jobId, String note) {
        requireRole(resident, Account.Role.RESIDENT);
        db.write(
                c -> {
                    var job =
                            query(
                                            c,
                                            "SELECT * FROM community_posts WHERE kind='JOB' AND"
                                                + " id=?",
                                            this::post,
                                            jobId)
                                    .stream()
                                    .findFirst()
                                    .orElseThrow(
                                            () -> new IllegalArgumentException("Job not found."));
                    if (!job.accepting())
                        throw new IllegalArgumentException("Applications have closed.");
                    return update(
                            c,
                            "INSERT INTO job_applications(job_id,resident_id,note) VALUES(?,?,?) ON"
                                + " CONFLICT DO NOTHING",
                            jobId,
                            resident.accountId(),
                            text(note, 2000));
                });
    }

    public void closeJob(Account coordinator, long id) {
        requireRole(coordinator, Account.Role.BESU);
        int count =
                db.write(
                        c ->
                                update(
                                        c,
                                        "UPDATE community_posts SET is_open=0 WHERE kind='JOB' AND"
                                            + " id=? AND publisher_id=?",
                                        id,
                                        coordinator.accountId()));
        if (count == 0) throw new IllegalArgumentException("Job not found in your postings.");
    }

    public List<Application> applications(Account actor) {
        String filter =
                switch (actor.role()) {
                    case RESIDENT -> "a.resident_id=?";
                    case BESU -> "j.publisher_id=?";
                    default ->
                            throw new IllegalArgumentException(
                                    "A resident or BESU account is required.");
                };
        return db.read(
                c ->
                        query(
                                c,
                                """
                                SELECT a.job_id,j.title,a.resident_id,r.full_name,a.note,a.status FROM job_applications a
                                JOIN community_posts j ON j.id=a.job_id JOIN accounts r ON r.account_id=a.resident_id WHERE
                                """
                                        + filter
                                        + " ORDER BY a.applied_at DESC",
                                r ->
                                        new Application(
                                                r.getLong(1),
                                                r.getString(2),
                                                r.getLong(3),
                                                r.getString(4),
                                                r.getString(5),
                                                r.getString(6)),
                                actor.accountId()));
    }

    public void review(Account coordinator, long job, long resident, String status) {
        requireRole(coordinator, Account.Role.BESU);
        if (!List.of("Shortlisted", "Declined").contains(status))
            throw new IllegalArgumentException("Choose an application decision.");
        int changed =
                db.write(
                        c ->
                                update(
                                        c,
                                        """
                                        UPDATE job_applications SET status=? WHERE job_id=? AND resident_id=? AND status='Received'
                                        AND EXISTS (SELECT 1 FROM community_posts WHERE id=? AND publisher_id=? AND kind='JOB')
                                        """,
                                        status,
                                        job,
                                        resident,
                                        job,
                                        coordinator.accountId()));
        if (changed == 0)
            throw new IllegalArgumentException(
                    "This application is unavailable or already reviewed.");
    }

    public void suggest(Account resident, UUID key, String message) {
        requireRole(resident, Account.Role.RESIDENT);
        db.write(
                c -> {
                    if (first(c, resident, key, "suggestion"))
                        update(
                                c,
                                "INSERT INTO resident_suggestions(resident_id,message) VALUES(?,?)",
                                resident.accountId(),
                                text(message, 1000));
                    return null;
                });
    }

    public List<Suggestion> suggestions(Account admin) {
        requireRole(admin, Account.Role.OFFICIAL_ADMIN);
        return db.read(
                c ->
                        query(
                                c,
                                "SELECT a.full_name,s.message FROM resident_suggestions s JOIN"
                                    + " accounts a ON a.account_id=s.resident_id ORDER BY s.id"
                                    + " DESC",
                                r -> new Suggestion(r.getString(1), r.getString(2))));
    }

    // Store the form key in the same transaction as its post, so refreshes and retries are safe.
    private boolean first(Connection c, Account actor, UUID key, String action)
            throws SQLException {
        return update(
                        c,
                        "INSERT INTO community_form_keys VALUES(?,?,?) ON CONFLICT DO NOTHING",
                        actor.accountId(),
                        action,
                        key.toString())
                == 1;
    }

    private static void requireRole(Account account, Account.Role role) {
        if (account.role() != role)
            throw new IllegalArgumentException("Your account cannot perform this action.");
    }

    private static String text(String value, int max) {
        if (value == null || value.isBlank() || value.strip().length() > max) {
            throw new IllegalArgumentException(
                    "Complete the required fields and check their lengths.");
        }
        return value.strip();
    }

    private Post post(ResultSet r) throws SQLException {
        return new Post(
                r.getLong("id"),
                r.getLong("publisher_id"),
                Kind.valueOf(r.getString("kind")),
                r.getString("title"),
                r.getString("details"),
                r.getString("location"),
                time(r.getString("starts_at")),
                time(r.getString("ends_at")),
                r.getString("phase"),
                r.getString("amount"),
                r.getString("period"),
                r.getBoolean("is_open"),
                r.getString("sample_art"));
    }

    private static LocalDateTime time(String value) {
        return value == null ? null : LocalDateTime.parse(value);
    }
}
