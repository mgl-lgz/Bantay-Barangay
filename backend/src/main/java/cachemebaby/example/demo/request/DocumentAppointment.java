package cachemebaby.example.demo.request;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class DocumentAppointment {
    public record BookingDetails(String officialName, String referenceNumber) {}

    public enum Status {
        CONFIRMED("Confirmed"),
        NEEDS_RESCHEDULING("Needs Rescheduling"),
        RESCHEDULED("Rescheduled"),
        CANCELLED("Cancelled"),
        CLAIMED("Claimed"),
        DECLINED("Declined");

        private final String label;

        Status(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    private final Request request;
    private final String documentName;
    private final LocalDateTime startsAt;
    private final LocalDateTime endsAt;
    private final List<String> requirements;
    private final Status status;
    private final String staffNote;
    private final BookingDetails bookingDetails;

    DocumentAppointment(Request request, String documentName, LocalDate date, AppointmentSession session,
                        List<String> requirements, String officialName, String referenceNumber) {
        this(request, documentName, session.startsOn(date), session.endsOn(date), requirements, Status.CONFIRMED, "",
                new BookingDetails(officialName, referenceNumber));
    }

    public DocumentAppointment(Request request, String documentName, LocalDateTime startsAt,
                               LocalDateTime endsAt, List<String> requirements, Status status, String staffNote) {
        this(request, documentName, startsAt, endsAt, requirements, status, staffNote, null);
    }

    private DocumentAppointment(Request request, String documentName, LocalDateTime startsAt, LocalDateTime endsAt,
                                List<String> requirements, Status status, String staffNote, BookingDetails bookingDetails) {
        if (request == null || request.category() != Request.Category.DOCUMENT) {
            throw new IllegalArgumentException("A document request is required for an appointment.");
        }
        if (documentName == null || documentName.isBlank()) {
            throw new IllegalArgumentException("Document name is required.");
        }
        String requestedName = request.documentType().filter(type -> type != Request.DocumentType.OTHER)
                .map(Request.DocumentType::getLabel).orElse(documentName.strip());
        if (!requestedName.equalsIgnoreCase(documentName.strip())) {
            throw new IllegalArgumentException("Choose an appointment for " + requestedName + ".");
        }
        if (startsAt == null || endsAt == null || !endsAt.isAfter(startsAt)) {
            throw new IllegalArgumentException("Provide a start time and a later end time.");
        }
        if (requirements == null || status == null) {
            throw new IllegalArgumentException("Provide the requirements list and appointment status.");
        }
        if (status == Status.NEEDS_RESCHEDULING && (staffNote == null || staffNote.isBlank())) {
            throw new IllegalArgumentException("A staff note is required when a visit needs rescheduling.");
        }

        this.request = request;
        this.documentName = requestedName;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.requirements = List.copyOf(requirements);
        this.status = status;
        this.staffNote = staffNote == null ? "" : staffNote.strip();
        this.bookingDetails = bookingDetails;
    }

    public LocalDate date() {
        return startsAt.toLocalDate();
    }

    public AppointmentSession session() {
        return AppointmentSession.at(startsAt);
    }

    public Optional<BookingDetails> bookingDetails() {
        return Optional.ofNullable(bookingDetails);
    }

    public long residentId() {
        return request.residentId();
    }

    public Request request() {
        return request;
    }

    public String documentName() {
        return documentName;
    }

    public String purpose() {
        return request.details();
    }

    public Request.Status requestStatus() {
        return request.status();
    }

    public LocalDateTime startsAt() {
        return startsAt;
    }

    public LocalDateTime endsAt() {
        return endsAt;
    }

    public List<String> requirements() {
        return requirements;
    }

    public Status status() {
        return switch (request.status()) {
            case COMPLETE -> Status.CLAIMED;
            case DECLINED -> Status.DECLINED;
            default -> status;
        };
    }

    public String staffNote() {
        return request.decision().declineReason().orElse(staffNote);
    }
}
