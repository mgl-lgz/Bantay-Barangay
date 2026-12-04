package cachemebaby.example.demo;

import cachemebaby.example.demo.account.Account;
import cachemebaby.example.demo.account.AccountRepository;
import cachemebaby.example.demo.report.Report;
import cachemebaby.example.demo.report.ReportAttachmentStorage;
import cachemebaby.example.demo.report.ReportRepository;
import cachemebaby.example.demo.report.ReportSubmissionService;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("local")
class DemoApplicationTests {
    @TempDir static Path directory;

    @DynamicPropertySource
    static void storageLocations(DynamicPropertyRegistry properties) {
        properties.add("bantay.appointments.database", () -> directory.resolve("test.db").toString());
        properties.add("bantay.reports.attachment-directory", () -> directory.resolve("photos").toString());
    }

    @Test
    void localProfileLoadsSampleAccounts(@Autowired AccountRepository accounts) {
        assertEquals(Account.Role.OFFICIAL_ADMIN, accounts.findById(1).orElseThrow().role());
        assertEquals(Account.Role.RESIDENT, accounts.findById(2).orElseThrow().role());
        assertEquals(Account.Role.RESIDENT, accounts.findById(3).orElseThrow().role());
        assertEquals(Account.Role.BESU, accounts.findById(4).orElseThrow().role());
        assertEquals(Account.Role.SK, accounts.findById(5).orElseThrow().role());
    }

    @Test
    void reportPhotoCanBeFoundInConfiguredFolder(@Autowired ReportSubmissionService submissions,
                                                @Autowired AccountRepository accounts) throws IOException {
        // A one-pixel PNG keeps the test independent of photos on the developer's computer.
        byte[] photo = Base64.getDecoder().decode(
                "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAAAAAA6fptVAAAACklEQVR4nGNgAAAAAgABSK+kcQAAAABJRU5ErkJggg==");
        Account resident = accounts.findById(2).orElseThrow();
        Report report = submissions.submit(resident, Report.Category.PUBLIC_INFRASTRUCTURE, Report.Severity.LOW,
                "Broken streetlight", "Barangay hall entrance", Report.MediaType.PHOTO, new ByteArrayInputStream(photo));

        assertEquals(resident.accountId(), report.residentId());
        assertEquals(Report.Status.SUBMITTED, report.status());
        String filename = report.attachment().orElseThrow().fileReference();
        assertArrayEquals(photo, Files.readAllBytes(directory.resolve("photos").resolve(filename)));
    }

    @Test
    void invalidDescriptionLeavesNoUpload(@TempDir Path folder) {
        Path uploads = folder.resolve("uploads");
        var submissions = new ReportSubmissionService(new ReportAttachmentStorage(uploads),
                new ReportRepository(folder.resolve("test.db")));
        var resident = new Account(2, "Resident", Account.Role.RESIDENT);
        assertThrows(IllegalArgumentException.class, () -> submissions.submit(resident, Report.Category.ENVIRONMENT,
                Report.Severity.LOW, " ", "Park", Report.MediaType.VIDEO, new ByteArrayInputStream(new byte[]{1})));
        assertFalse(Files.exists(uploads));
    }

}
