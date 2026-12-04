package cachemebaby.example.demo.request;

import java.util.UUID;

public final class TransportationRequest extends ServiceRequest {
    public TransportationRequest(long residentId, String details) {
        this(UUID.randomUUID(), residentId, details, submittedDecision());
    }

    TransportationRequest(UUID id, long residentId, String details, Decision decision) {
        super(id, residentId, Category.TRANSPORTATION_ASSISTANCE, details, decision);
    }
}
