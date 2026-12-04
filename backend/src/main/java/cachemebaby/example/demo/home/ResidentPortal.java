package cachemebaby.example.demo.home;

import cachemebaby.example.demo.account.*;
import cachemebaby.example.demo.emergency.Hotline;
import cachemebaby.example.demo.report.*;
import cachemebaby.example.demo.request.*;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.web.servlet.MultipartProperties;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.security.Principal;
import java.time.LocalDate;
import java.util.*;

@Controller
@RequestMapping("/resident")
public class ResidentPortal {
    private static final Set<String> SCREENS =
            Set.of(
                    "home",
                    "emergency",
                    "report",
                    "requests",
                    "account",
                    "request-history",
                    "report-history",
                    "sk",
                    "jobs",
                    "guide",
                    "transparency");
    private final AccountRepository accounts;
    private final AppointmentSchedule schedule;
    private final ReportRepository reports;
    private final ReportSubmissionService submissions;
    private final ServiceRequestRepository services;
    private final CommunityRepository community;
    private final long maxBytes;
    private final BarangayGuide guide;

    // These are the contact numbers printed in the team's demo design.
    private static final List<Hotline> DEMO_HOTLINES =
            List.of(
                    new Hotline("Barangay Hall", "097-289-927"),
                    new Hotline("Police", "840-084-909"),
                    new Hotline("Fire Station", "974-864-927"),
                    new Hotline("Ambulance", "911"),
                    new Hotline("BFP", "986-976-809"));

    public ResidentPortal(
            AccountRepository accounts,
            AppointmentSchedule schedule,
            ReportRepository reports,
            ReportSubmissionService submissions,
            ServiceRequestRepository services,
            CommunityRepository community,
            MultipartProperties uploads,
            @Value("${bantay.guide.registration-url:https://www.philhealth.gov.ph/members/}")
                    String registrationUrl,
            @Value("${bantay.guide.benefits-url:https://www.sss.gov.ph/}") String benefitsUrl) {
        this.accounts = accounts;
        this.schedule = schedule;
        this.reports = reports;
        this.submissions = submissions;
        this.services = services;
        this.community = community;
        this.maxBytes = uploads.getMaxFileSize().toBytes();
        this.guide = new BarangayGuide(registrationUrl, benefitsUrl);
    }

    @GetMapping("/{page}")
    public String page(@PathVariable String page, Principal user, Model model) {
        if (!SCREENS.contains(page)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        Account resident = accounts.signedIn(user);
        model.addAttribute("page", page);
        model.addAttribute("resident", resident);
        model.addAttribute("formKey", UUID.randomUUID());
        model.addAttribute("categories", Report.Category.values());
        model.addAttribute("severities", Report.Severity.values());
        model.addAttribute("maxBytes", maxBytes);
        switch (page) {
            case "home" -> {
                var status = new AppointmentStatus(resident, schedule.appointmentsFor(resident));
                model.addAttribute("visit", status.nextAppointment().orElse(null));
                model.addAttribute("prompt", status.requestPrompt().orElse(null));
                model.addAttribute("notices", community.notices());
            }
            case "request-history", "requests" -> {
                model.addAttribute("documents", Request.DocumentType.values());
                model.addAttribute("calendar", schedule.calendar());
                model.addAttribute("bookings", schedule.appointmentsFor(resident));
                model.addAttribute("services", services.forResident(resident));
            }
            case "report-history" -> model.addAttribute("reports", reports.reportsFor(resident));
            case "account" ->
                    model.addAttribute("email", accounts.emailFor(resident.accountId()).orElse(""));
            case "jobs" -> {
                var applications = new HashMap<Long, CommunityRepository.Application>();
                community.applications(resident).forEach(a -> applications.put(a.jobId(), a));
                model.addAttribute("applications", applications);
                model.addAttribute(
                        "jobs",
                        community.posts(CommunityRepository.Kind.JOB).stream()
                                .filter(p -> p.accepting() || applications.containsKey(p.id()))
                                .toList());
            }
            case "sk" ->
                    model.addAttribute(
                            "activities", community.posts(CommunityRepository.Kind.ACTIVITY));
            case "transparency" -> {
                model.addAttribute("projects", community.posts(CommunityRepository.Kind.PROJECT));
                model.addAttribute("budgets", community.posts(CommunityRepository.Kind.BUDGET));
                model.addAttribute("finances", community.posts(CommunityRepository.Kind.FINANCE));
            }
            case "emergency" -> model.addAttribute("hotlines", DEMO_HOTLINES);
            case "guide" -> {
                model.addAttribute(
                        "registrationUrl",
                        guide.linkFor(BarangayGuide.Topic.ID_REGISTRATION_AND_LICENSES));
                model.addAttribute(
                        "benefitsUrl",
                        guide.linkFor(BarangayGuide.Topic.BENEFITS_AND_CONTRIBUTIONS));
            }
        }
        return "resident";
    }

    @GetMapping("/search")
    @ResponseBody
    public List<CommunityRepository.SearchHit> search(@RequestParam String q) {
        return community.search(q);
    }

    @PostMapping("/requests")
    public String request(
            Principal user,
            @RequestParam UUID key,
            @RequestParam Request.Category category,
            @RequestParam String details,
            @RequestParam(required = false) Request.DocumentType document,
            @RequestParam(defaultValue = "") String other,
            @RequestParam(defaultValue = "") String slot,
            RedirectAttributes flash) {
        var resident = accounts.signedIn(user);
        if (details.length() > 2000)
            throw new IllegalArgumentException("Use up to 2,000 characters for the request.");
        ServiceRequest request = ServiceRequest.fromForm(key, resident.accountId(), category, document, details);
        if (category == Request.Category.DOCUMENT) {
            String[] parts = slot.split("/", -1);
            if (parts.length != 2)
                throw new IllegalArgumentException("Choose an available date and session.");
            LocalDate date = LocalDate.parse(parts[0]);
            AppointmentSession session = AppointmentSession.valueOf(parts[1]);
            String name =
                    document == Request.DocumentType.OTHER ? other.strip() : document.getLabel();
            if (name.isBlank() || name.length() > 120)
                throw new IllegalArgumentException(
                        "Enter the specific document name (up to 120 characters).");
            var slip = schedule.book(resident, request, name, date, session);
            flash.addFlashAttribute(
                    "message",
                    "Appointment booked · "
                            + slip.bookingDetails().orElseThrow().referenceNumber());
        } else {
            services.submit(resident, request);
            flash.addFlashAttribute("message", "Service request submitted.");
        }
        return "redirect:/resident/request-history";
    }

    @PostMapping("/reports")
    @ResponseBody
    public Receipt report(
            Principal user,
            @RequestParam UUID key,
            @RequestParam String category,
            @RequestParam String severity,
            @RequestParam String location,
            @RequestParam String description,
            @RequestParam MultipartFile media)
            throws IOException {
        if (media.isEmpty() || media.getSize() > maxBytes)
            throw new IllegalArgumentException("Choose a photo or video up to 25 MB.");
        String mime = Objects.toString(media.getContentType(), "");
        Report.MediaType type;
        if (mime.startsWith("image/")) type = Report.MediaType.PHOTO;
        else if (mime.startsWith("video/")) type = Report.MediaType.VIDEO;
        else throw new IllegalArgumentException("Choose an image or video file.");
        try (var stream = media.getInputStream()) {
            var report =
                    submissions.submit(
                            accounts.signedIn(user),
                            Report.Category.fromForm(category),
                            Report.Severity.fromForm(severity),
                            description,
                            location,
                            type,
                            stream,
                            key);
            return new Receipt(report.reportId(), report.status().getLabel());
        }
    }

    public record Receipt(long reportId, String status) {}

    @PostMapping("/jobs/{id}/apply")
    public String apply(
            Principal user,
            @PathVariable long id,
            @RequestParam String note,
            RedirectAttributes flash) {
        community.apply(accounts.signedIn(user), id, note);
        flash.addFlashAttribute("message", "Application received by BESU.");
        return "redirect:/resident/jobs";
    }

    @PostMapping("/suggestions")
    public String suggestion(
            Principal user,
            @RequestParam UUID key,
            @RequestParam String message,
            RedirectAttributes flash) {
        community.suggest(accounts.signedIn(user), key, message);
        flash.addFlashAttribute("message", "Your suggestion was sent to the barangay officials.");
        return "redirect:/resident/home";
    }
}
