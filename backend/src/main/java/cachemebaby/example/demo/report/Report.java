package cachemebaby.example.demo.report;

import cachemebaby.example.demo.account.Account;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

public class Report {
    public enum Category{
        WASTE_MANAGEMENT("Waste Management", "Missed collection or uncollected garbage"),
        ENVIRONMENT("Environment", "Pollution or concerns about green spaces"),
        BARANGAY_SERVICES("Barangay Services and Facilities", "Issues at barangay or shared facilities."),
        PUBLIC_INFRASTRUCTURE("Public Infrastructure", "Damaged roads, drains or streetlights"),
        COMMUNITY_SAFETY("Community Safety", "Hazards in shared spaces"),
        PUBLIC_BEHAVIOR("Public Behavior", "Noise or disturbances in the neighborhood");
        
        //initializer/attributes
        public final String label;
        public final String example;

        //constructor
        Category(String label, String example) {
            this.label = label;
            this.example = example;
        }

        //traversing to find the submitted text refer to
        public static Category fromForm(String value) { // fromForm() answers which of the six report categoriewa this submitted text refer to?
            for (Category category : values()) {
                if (category.name().equals(value)) {
                    return category;
                }
            }
            throw new IllegalArgumentException("Choose one of the six report categories");
        }
    }

    public enum Severity {
        LOW("Low"), MEDIUM("Medium"), HIGH("High");

        public final String label; // noticed that there's no example because the enum doesn't have examples.

        //constructor
        Severity(String label) {
            this.label = label;
        }

        public static Severity fromForm(String value) {
            for (Severity severity : values()) {
                if (severity.name().equals(value)) {
                    return severity;
                }
            }
            throw new IllegalArgumentException("Choose a severity.");
        }
    }

    public enum Status{
        SUBMITTED("Submitted"), ACKNOWLEDGED("Acknowledged"),
        IN_PROGRESS("In Progress"), RESOLVED("Resolved");

        private final String label;

        //constructor
        Status(String label) {
            this.label = label;
        }

        //getter
        public String getLabel() {
            return label;
        }

        //this is like a linked list that points the next status
        public Status next() {
            return switch(this) {
                case SUBMITTED -> ACKNOWLEDGED;
                case ACKNOWLEDGED -> IN_PROGRESS;
                case IN_PROGRESS -> RESOLVED;
                case RESOLVED -> null;
            };
        }
    }

    public enum MediaType {
        PHOTO, VIDEO
    }

    public record Attachment(MediaType type, String fileReference) {
        public Attachment {
            if (type == null) {
                throw new IllegalArgumentException("Choose photo or video.");
            }
            if (fileReference == null || fileReference.isBlank()) {
                throw new IllegalArgumentException("An uploaded file reference is required.");
            }
            fileReference = fileReference.strip();
        }
    }

    // New reports can keep the reference returned by file storage.
    public Report(long residentId, Category category, Severity severity,
                  String description, String location, Attachment attachment) {
        this(0, residentId, category, severity, description, location,
                Status.SUBMITTED, nowInManila(), false, attachment);
    }

    // Older callers only recorded whether a photo existed.
    public Report(long residentId, Category category, Severity severity,
                  String description, String location, boolean hasPhoto) {
        this(0, residentId, category, severity, description, location,
                Status.SUBMITTED, nowInManila(), hasPhoto);
    }

    Report(long reportId, long residentId, Category category, Severity severity,
            String description, String location, Status status, LocalDateTime filedAt,
            boolean hasPhoto) {
        this(reportId, residentId, category, severity, description, location,
                status, filedAt, hasPhoto, null);
    }

    public record Details(Category category, Severity severity, String description, String location) {
        public Details {
            if (category == null) {
                throw new IllegalArgumentException("Choose a report category.");
            }
            if (severity == null) {
                throw new IllegalArgumentException("Choose a severity.");
            }
            description = requiredText(description, "Description", 2000);
            location = requiredText(location, "Location", 200);
        }
    }

    private Report(long reportId, long residentId, Category category, Severity severity,
                   String description, String location, Status status, LocalDateTime filedAt,
                   boolean legacyHasPhoto, Attachment attachment) {
        this(reportId, residentId, new Details(category, severity, description, location),
                status, filedAt, legacyHasPhoto, attachment, null);
    }

    Report(long reportId, long residentId, Details details, Status status, LocalDateTime filedAt,
           boolean legacyHasPhoto, Attachment attachment, ReportRepository repository) {
        this.repository = repository;
        this.reportId = reportId;
        this.residentId = residentId;
        this.details = details;
        this.status = status;
        this.filedAt = filedAt;
        this.attachment = attachment;
        this.hasPhoto = attachment == null ? legacyHasPhoto : attachment.type() == MediaType.PHOTO;
    }

    public synchronized void changeStatusTo(Account official, Status requested) {
        if (official == null || official.role() != Account.Role.OFFICIAL_ADMIN) {
            throw new IllegalArgumentException("A barangay official account is required to update report status.");
        }

        Status expected = status.next();
        
        if (expected == null) {
            throw new IllegalArgumentException("This report is already resolved.");
        }

        if (requested != expected) {
            throw new IllegalArgumentException(
                "The next step for this report is " + expected.getLabel() + ".");
        }
        if (repository != null) {
            repository.changeStatus(reportId, status, requested);
        }
        status = requested;
    }

    private static String requiredText(String value, String field, int limit) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required.");
        }

        String trimmed = value.strip();
        if (trimmed.length() > limit) {
            throw new IllegalArgumentException(field + " may contain up to " + limit + " characters.");
        }
        return trimmed;
    }

    static LocalDateTime nowInManila() {
        return LocalDateTime.now(ZoneId.of("Asia/Manila"));
    }

    private final ReportRepository repository;
    private final long reportId;
    private final long residentId;
    private final Details details;
    private final LocalDateTime filedAt;
    private final boolean hasPhoto;
    private final Attachment attachment;
    private Status status = Status.SUBMITTED; //to initialize the starting status of every report

    public long residentId() {
        return residentId;
    }

    public long reportId() {
        return reportId;
    }

    public LocalDateTime filedAt() {
        return filedAt;
    }

    public Details details() {
        return details;
    }

    public synchronized Status status() {
        return status;
    }

    public String description() {
        return details.description();
    }

    public boolean hasPhoto() {
        return hasPhoto;
    }

    public Optional<Attachment> attachment() {
        return Optional.ofNullable(attachment);
    }
}
