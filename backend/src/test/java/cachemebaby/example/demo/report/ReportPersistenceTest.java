package cachemebaby.example.demo.report;

import cachemebaby.example.demo.account.Account;
import cachemebaby.example.demo.account.AccountHistory;
import cachemebaby.example.demo.account.AccountRepository;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class ReportPersistenceTest {
    @TempDir Path directory;
    private Path file;
    private Account resident, otherResident, official;
    private ReportSubmissionService submissions;

    @BeforeEach
    void setUp() {
        file = directory.resolve("barangay.db");
        var accounts = new AccountRepository(file);
        accounts.addSampleProfiles();
        resident = accounts.findById(2).orElseThrow();
        otherResident = accounts.findById(3).orElseThrow();
        official = accounts.findById(1).orElseThrow();
        submissions = new ReportSubmissionService(new ReportAttachmentStorage(directory.resolve("uploads")),
                new ReportRepository(file));
    }

    private Report submit(Account actor) throws IOException {
        return submissions.submit(actor, Report.Category.ENVIRONMENT, Report.Severity.HIGH,
                "Blocked creek", "Near the bridge", Report.MediaType.VIDEO, new ByteArrayInputStream(new byte[]{1, 2}));
    }

    @Test
    void residentHistorySurvivesReopeningAndStatusChanges() throws IOException {
        Report filed = submit(resident);
        submit(otherResident);
        var reopened = new ReportRepository(file);
        var reports = reopened.reportsFor(resident);
        assertEquals(1, reports.size());
        Report saved = reports.getFirst();
        assertTrue(saved.reportId() > 0);
        assertEquals(filed.reportId(), saved.reportId());
        assertEquals(filed.filedAt(), saved.filedAt());
        assertEquals(filed.details(), saved.details());
        assertEquals(filed.attachment(), saved.attachment());
        assertThrows(IllegalArgumentException.class, () -> saved.changeStatusTo(resident, Report.Status.ACKNOWLEDGED));
        saved.changeStatusTo(official, Report.Status.ACKNOWLEDGED);
        assertThrows(IllegalStateException.class, () -> filed.changeStatusTo(official, Report.Status.ACKNOWLEDGED));

        var history = AccountHistory.load(resident, List.of(), new ReportRepository(file), List.of());
        assertEquals(List.of(new AccountHistory.ReportEntry("Blocked creek", Report.Status.ACKNOWLEDGED)), history.reports());
        assertEquals(Report.Status.SUBMITTED, reopened.reportsFor(otherResident).getFirst().status());
    }

    @Test
    void failedDatabaseInsertRemovesItsUpload() throws IOException {
        var unknownResident = new Account(999, "Unknown", Account.Role.RESIDENT);
        assertThrows(IllegalStateException.class, () -> submit(unknownResident));
        try (var files = Files.list(directory.resolve("uploads"))) {
            assertEquals(0, files.count());
        }
    }
}
