package cachemebaby.example.demo.reports;

import java.time.LocalDateTime;
import java.time.ZoneId;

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

    //constructor to give the field a value when a report is created
    public Report(long residentId, Category category, Severity severity,
                    String description, String location, boolean hasPhoto){
            this(0, residentId, category, severity, description, location,
                    Status.SUBMITTED, nowInManila(), hasPhoto);
        }

    Report(long reportId, long residentId, Category category, Severity severity,
            String description, String location, Status status, LocalDateTime filedAt,
            boolean hasPhoto) {
        if (category == null) {
            throw new IllegalArgumentException("Choose a report category.");
        }
        if (severity == null){
            throw new IllegalArgumentException("Choose a severity.");
        }

        this.reportId = reportId;
        this.residentId = residentId;
        this.category = category;
        this.severity = severity;
        this.description = requiredText(description, "Description", 2000); // requires user to put description
        this.location = requiredText(location, "Location", 200);
        this.status = status;
        this.filedAt = filedAt;
        this.hasPhoto = hasPhoto;
        }

    //calls the next status
    public void changeStatusTo(Status requested){
        Status expected = status.next();
        
        if (expected == null) {
            throw new IllegalArgumentException("This report is already resolved.");
        }

        if (requested != expected) {
            throw new IllegalArgumentException(
                "The next step for this report is " + expected.getLabel() + ".");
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

    private final long reportId;
    private final long residentId;
    private final Category category;
    private final Severity severity;
    private final String description;
    private final String location;
    private final LocalDateTime filedAt;
    private final boolean hasPhoto;
    private Status status = Status.SUBMITTED; //to initialize the starting status of every report

    public Status status() {
        return status;
    }

    public String description() {
        return description;
    }
}
