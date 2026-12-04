package cachemebaby.example.demo.request;

import java.util.UUID;

public final class FacilityRequest extends ServiceRequest {
    public FacilityRequest(long residentId, String details) {
        this(UUID.randomUUID(), residentId, details, submittedDecision());
    }

    FacilityRequest(UUID id, long residentId, String details, Decision decision) {
        super(id, residentId, Category.BARANGAY_FACILITIES, details, decision);
    }
}
