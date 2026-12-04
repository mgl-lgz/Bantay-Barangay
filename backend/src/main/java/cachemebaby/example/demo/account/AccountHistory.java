package cachemebaby.example.demo.account;

import cachemebaby.example.demo.report.Report;
import cachemebaby.example.demo.report.ReportRepository;
import cachemebaby.example.demo.request.DocumentAppointment;
import cachemebaby.example.demo.request.Request;
import java.util.List;
import java.util.Optional;

public class AccountHistory {
    public record RequestEntry(Request.Category category, String details, Request.Status status,
                               Optional<Request.DocumentType> documentType, Optional<String> declineReason) {
        public RequestEntry(Request.Category category, String details, Request.Status status,
                            Optional<Request.DocumentType> documentType) {
            this(category, details, status, documentType, Optional.empty());
        }
        public RequestEntry(Request.Category category, String details, Request.Status status) {
            this(category, details, status, Optional.empty());
        }

        private static RequestEntry from(Request request) {
            var decision = request.decision();
            return new RequestEntry(request.category(), request.details(), decision.status(),
                    request.documentType(), decision.declineReason());
        }
    }
    public record ReportEntry(String description, Report.Status status) {}

    private final List<RequestEntry> requests;
    private final List<ReportEntry> reports;
    private final List<DocumentAppointment> appointmentSlips;

    // Build a fresh history when the resident opens Account so the entries show the latest statuses.
    public static AccountHistory load(Account resident, List<Request> requests, ReportRepository reports,
                                      List<DocumentAppointment> appointments) {
        return new AccountHistory(resident, requests, reports.reportsFor(resident), appointments);
    }

    public AccountHistory(Account resident, List<Request> requests, List<Report> reports,
                          List<DocumentAppointment> appointments) {
        if (resident == null || resident.role() != Account.Role.RESIDENT) {
            throw new IllegalArgumentException("A resident account is required to view personal history.");
        }

        long residentId = resident.accountId();
        this.requests = requests.stream()
                .filter(request -> request.residentId() == residentId)
                .map(RequestEntry::from)
                .toList();
        this.reports = reports.stream()
                .filter(report -> report.residentId() == residentId)
                .map(report -> new ReportEntry(report.description(), report.status()))
                .toList();
        this.appointmentSlips = appointments.stream()
                .filter(appointment -> appointment.residentId() == residentId)
                .toList();
    }

    public List<RequestEntry> requests() {
        return requests;
    }

    public List<ReportEntry> reports() {
        return reports;
    }

    public List<DocumentAppointment> appointmentSlips() {
        return appointmentSlips;
    }
}
