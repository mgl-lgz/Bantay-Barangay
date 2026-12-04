package cachemebaby.example.demo.request;

import cachemebaby.example.demo.account.Account;
import java.util.Optional;
import java.util.UUID;

public class Request {
    public enum Category {
        DOCUMENT,
        BARANGAY_FACILITIES,
        MEDICAL_ASSISTANCE,
        TRANSPORTATION_ASSISTANCE;

        public String getLabel() {
            return switch (this) {
                case DOCUMENT -> "Documents";
                case BARANGAY_FACILITIES -> "Barangay Facilities";
                case MEDICAL_ASSISTANCE -> "Medical Assistance";
                case TRANSPORTATION_ASSISTANCE -> "Transportation Assistance";
            };
        }
    }

    public enum DocumentType {
        BARANGAY_CLEARANCE("Barangay Clearance"),
        CERTIFICATE_OF_RESIDENCY("Certificate of Residency"),
        CERTIFICATE_OF_INDIGENCY("Certificate of Indigency"),
        FIRST_TIME_JOB_SEEKER_CERTIFICATE("Certificate of First Time Job Seeker"),
        OTHER("Other");

        private final String label;

        DocumentType(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    public enum Status {
        SUBMITTED("Submitted"),
        APPROVED("Approved"),
        COMPLETE("Complete"),
        DECLINED("Declined");

        private final String label;

        Status(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }

        public Status next() {
            return switch (this) {
                case SUBMITTED -> APPROVED;
                case APPROVED -> COMPLETE;
                case COMPLETE, DECLINED -> null;
            };
        }
    }

    public record Decision(Status status, Optional<String> declineReason) {}

    private final long residentId;
    private final UUID requestId;
    private final Category category;
    private final DocumentType documentType;
    private final String details;
    private Decision decision;
    private AppointmentRepository repository;

    public Request(long residentId, Category category, String details) {
        this(residentId, category, details, null);
    }

    public static Request forDocument(long residentId, DocumentType documentType, String purpose) {
        if (documentType == null) {
            throw new IllegalArgumentException("Choose a document to request.");
        }
        return new Request(residentId, Category.DOCUMENT, purpose, documentType);
    }

    public static Request fromForm(UUID id, long residentId, Category category, DocumentType document, String details) {
        if (id == null || ((category == Category.DOCUMENT) != (document != null))) {
            throw new IllegalArgumentException("Choose the service and, for Documents, the document type.");
        }
        return new Request(id, residentId, category, details, document, new Decision(Status.SUBMITTED, Optional.empty()));
    }

    private Request(long residentId, Category category, String details, DocumentType documentType) {
        this(UUID.randomUUID(), residentId, category, details, documentType,
                new Decision(Status.SUBMITTED, Optional.empty()));
    }

    Request(UUID requestId, long residentId, Category category, String details, DocumentType documentType, Decision decision) {
        if (category == null) {
            throw new IllegalArgumentException("Choose a request category.");
        }
        if (details == null || details.isBlank()) {
            throw new IllegalArgumentException("Request details are required.");
        }

        this.residentId = residentId;
        this.requestId = requestId;
        this.decision = decision;
        this.category = category;
        this.documentType = documentType;
        this.details = details.strip();
    }

    public synchronized void changeStatusTo(Account official, Status requested) {
        changeStatusTo(official, requested, null);
    }

    public synchronized void changeStatusTo(Account official, Status requested, String reason) {
        if (official == null || official.role() != Account.Role.OFFICIAL_ADMIN) {
            throw new IllegalArgumentException("A barangay official account is required to update request status.");
        }

        Status current = status();
        if (requested == Status.DECLINED) {
            if (current != Status.SUBMITTED) {
                throw new IllegalArgumentException("Only a submitted request can be declined.");
            }
            if (reason == null || reason.isBlank()) {
                throw new IllegalArgumentException("Tell the resident why the request was declined.");
            }
        } else if (requested == null || requested != current.next() || reason != null) {
            throw new IllegalArgumentException("Invalid status change from " + current.getLabel() + ".");
        }
        var updated = new Decision(requested, Optional.ofNullable(reason).map(String::strip));
        if (repository != null) {
            repository.changeRequestStatus(requestId, current, updated);
        }
        decision = updated;
    }

    public long residentId() {
        return residentId;
    }

    public Category category() {
        return category;
    }

    public Optional<DocumentType> documentType() {
        return Optional.ofNullable(documentType);
    }

    public String details() {
        return details;
    }

    public synchronized Status status() {
        return decision().status();
    }

    public synchronized Decision decision() {
        return repository == null ? decision : repository.requestDecision(requestId);
    }

    public UUID requestId() {
        return requestId;
    }

    synchronized void storedIn(AppointmentRepository repository) {
        this.repository = repository;
    }
}
