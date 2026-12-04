package cachemebaby.example.demo.request;

import cachemebaby.example.demo.account.AccountRepository;
import java.nio.file.Path;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.*;

class ServiceRequestTest {
    static Stream<Arguments> residentServices() {
        return Stream.of(
                Arguments.of(Request.Category.BARANGAY_FACILITIES, FacilityRequest.class),
                Arguments.of(Request.Category.MEDICAL_ASSISTANCE, MedicalAssistanceRequest.class),
                Arguments.of(Request.Category.TRANSPORTATION_ASSISTANCE, TransportationRequest.class));
    }

    @ParameterizedTest
    @MethodSource("residentServices")
    void submittingAndReloadingKeepsTheServiceTypeAndDecision(Request.Category category,
            Class<? extends ServiceRequest> expectedType, @TempDir Path directory) {
        Path file = directory.resolve("services.db");
        var accounts = new AccountRepository(file);
        accounts.addSampleProfiles();
        var resident = accounts.findById(2).orElseThrow();
        var admin = accounts.findById(1).orElseThrow();
        var services = new ServiceRequestRepository(file.toString());

        UUID id = UUID.randomUUID();
        ServiceRequest request = ServiceRequest.fromForm(id, resident.accountId(), category, null, "  For school  ");
        assertInstanceOf(expectedType, request);
        services.submit(resident, request);
        services.submit(resident, request);
        assertEquals(1, services.forAdmin(admin).size());
        var submitted = services.forAdmin(admin).getFirst().request();
        assertInstanceOf(expectedType, submitted);
        assertEquals(Request.Status.SUBMITTED, submitted.status());
        services.decide(admin, id, Request.Status.DECLINED, "  Missing endorsement  ");

        var reopened = new ServiceRequestRepository(file.toString());
        var saved = reopened.forResident(resident).getFirst().request();
        assertInstanceOf(expectedType, saved);
        assertEquals(id, saved.requestId());
        assertEquals(resident.accountId(), saved.residentId());
        assertEquals(category, saved.category());
        assertTrue(saved.documentType().isEmpty());
        assertEquals("For school", saved.details());
        assertEquals(Request.Status.DECLINED, saved.status());
        assertEquals("Missing endorsement", saved.decision().declineReason().orElseThrow());
    }

    @Test
    void formRequiresADocumentSelectionOnlyForDocuments() {
        UUID id = UUID.randomUUID();
        var document = Request.DocumentType.FIRST_TIME_JOB_SEEKER_CERTIFICATE;
        var request = ServiceRequest.fromForm(id, 2, Request.Category.DOCUMENT, document, "For work");
        assertInstanceOf(DocumentRequest.class, request);
        assertEquals(document, request.documentType().orElseThrow());
        assertEquals(id, request.requestId());
        assertThrows(IllegalArgumentException.class,
                () -> ServiceRequest.fromForm(id, 2, Request.Category.DOCUMENT, null, "For work"));
        assertThrows(IllegalArgumentException.class,
                () -> ServiceRequest.fromForm(id, 2, Request.Category.BARANGAY_FACILITIES, document, "For work"));
    }
}
