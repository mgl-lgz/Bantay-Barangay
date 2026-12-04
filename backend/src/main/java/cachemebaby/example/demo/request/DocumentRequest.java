package cachemebaby.example.demo.request;

import java.util.Optional;
import java.util.UUID;

public final class DocumentRequest extends ServiceRequest {
    private final DocumentType document;

    public DocumentRequest(long residentId, DocumentType document, String purpose) {
        this(UUID.randomUUID(), residentId, requireDocument(document), purpose, submittedDecision());
    }

    // Older bookings may have only a document name on the appointment slip.
    DocumentRequest(UUID id, long residentId, DocumentType document, String purpose, Decision decision) {
        super(id, residentId, Category.DOCUMENT, purpose, decision);
        this.document = document;
    }

    private static DocumentType requireDocument(DocumentType document) {
        if (document == null) {
            throw new IllegalArgumentException("Choose a document to request.");
        }
        return document;
    }

    @Override
    public Optional<DocumentType> documentType() {
        return Optional.ofNullable(document);
    }
}
