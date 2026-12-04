package cachemebaby.example.demo.request;

import java.util.UUID;

/** Parent of the four services that a resident can request through the portal. */
public abstract class ServiceRequest extends Request {
    ServiceRequest(UUID id, long residentId, Category category, String details, Decision decision) {
        super(id, residentId, category, details, decision);
    }

    public static ServiceRequest fromForm(UUID id, long residentId, Category category,
                                          DocumentType document, String details) {
        if (id == null || ((category == Category.DOCUMENT) != (document != null))) {
            throw new IllegalArgumentException("Choose the service and, for Documents, the document type.");
        }
        return forCategory(id, residentId, category, document, details, submittedDecision());
    }

    // A new form and a saved SQLite row use the same mapping from category to Java class.
    static ServiceRequest forCategory(UUID id, long residentId, Category category, DocumentType document,
                                      String details, Decision decision) {
        if (category == null) {
            throw new IllegalArgumentException("Choose a request category.");
        }
        return switch (category) {
            case DOCUMENT -> new DocumentRequest(id, residentId, document, details, decision);
            case MEDICAL_ASSISTANCE -> new MedicalAssistanceRequest(id, residentId, details, decision);
            case BARANGAY_FACILITIES -> new FacilityRequest(id, residentId, details, decision);
            case TRANSPORTATION_ASSISTANCE -> new TransportationRequest(id, residentId, details, decision);
        };
    }
}
