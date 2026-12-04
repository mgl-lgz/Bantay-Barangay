package cachemebaby.example.demo.request;

import java.util.UUID;

public final class MedicalAssistanceRequest extends ServiceRequest {
    public MedicalAssistanceRequest(long residentId, String details) {
        this(UUID.randomUUID(), residentId, details, submittedDecision());
    }

    MedicalAssistanceRequest(UUID id, long residentId, String details, Decision decision) {
        super(id, residentId, Category.MEDICAL_ASSISTANCE, details, decision);
    }
}
