package cachemebaby.example.demo.report;

import cachemebaby.example.demo.account.Account;
import java.io.IOException;
import java.io.InputStream;
import org.springframework.stereotype.Service;

@Service
public class ReportSubmissionService {
    private final ReportAttachmentStorage storage;
    private final ReportRepository reports;

    public ReportSubmissionService(ReportAttachmentStorage storage, ReportRepository reports) {
        this.storage = storage;
        this.reports = reports;
    }

    // The caller closes the upload stream after submit returns.
    public Report submit(Account resident, Report.Category category, Report.Severity severity,
                         String description, String location, Report.MediaType type, InputStream contents)
            throws IOException {
        return submit(resident, category, severity, description, location, type, contents, null);
    }

    public Report submit(Account resident, Report.Category category, Report.Severity severity, String description,
                         String location, Report.MediaType type, InputStream contents, java.util.UUID submissionKey)
            throws IOException {
        if (resident == null || resident.role() != Account.Role.RESIDENT) {
            throw new IllegalArgumentException("A resident account is required to submit a report.");
        }
        var details = new Report.Details(category, severity, description, location);
        Report.Attachment attachment = storage.save(type, contents);
        try {
            var saved = reports.save(resident.accountId(), details, attachment, submissionKey);
            if (!saved.attachment().orElseThrow().equals(attachment)) storage.discard(attachment);
            return saved;
        } catch (RuntimeException failure) {
            try {
                storage.discard(attachment);
            } catch (IOException cleanupFailure) {
                failure.addSuppressed(cleanupFailure);
            }
            throw failure;
        }
    }
}
