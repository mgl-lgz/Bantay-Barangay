package cachemebaby.example.demo.account;

import cachemebaby.example.demo.home.CommunityRepository;
import cachemebaby.example.demo.home.CommunityRepository.Kind;
import cachemebaby.example.demo.report.Report;
import cachemebaby.example.demo.report.ReportRepository;
import cachemebaby.example.demo.request.*;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/staff")
public class StaffPortal {
    private final AccountRepository accounts;
    private final AppointmentSchedule schedule;
    private final ReportRepository reports;
    private final ServiceRequestRepository services;
    private final CommunityRepository community;

    public StaffPortal(
            AccountRepository accounts,
            AppointmentSchedule schedule,
            ReportRepository reports,
            ServiceRequestRepository services,
            CommunityRepository community) {
        this.accounts = accounts;
        this.schedule = schedule;
        this.reports = reports;
        this.services = services;
        this.community = community;
    }

    @GetMapping
    public String dashboard(
            Principal user, @RequestParam(defaultValue = "") String tab, Model model) {
        var actor = accounts.signedIn(user);
        List<String> tabs =
                switch (actor.role()) {
                    case OFFICIAL_ADMIN ->
                            List.of(
                                    "Appointments",
                                    "Reports",
                                    "Requests",
                                    "Transparency",
                                    "Announcements",
                                    "Suggestions");
                    case SK -> List.of("Activities", "Appointments");
                    case BESU -> List.of("Jobs", "Applications", "Appointments");
                    default -> throw new IllegalArgumentException("A staff account is required.");
                };
        if (!tabs.contains(tab)) tab = tabs.getFirst();
        model.addAttribute("actor", actor);
        model.addAttribute("tabs", tabs);
        model.addAttribute("tab", tab);
        model.addAttribute("formKey", UUID.randomUUID());
        model.addAttribute("today", LocalDate.now(CommunityRepository.MANILA));
        model.addAttribute("admin", actor.role() == Account.Role.OFFICIAL_ADMIN);
        switch (tab) {
            case "Appointments" -> {
                model.addAttribute("calendar", schedule.calendar());
                if (actor.role() == Account.Role.OFFICIAL_ADMIN) {
                    model.addAttribute("names", accounts.namesForAdmin(actor));
                    model.addAttribute("bookings", schedule.staffBookings(actor));
                }
            }
            case "Reports" -> {
                model.addAttribute("names", accounts.namesForAdmin(actor));
                model.addAttribute("reports", reports.staffReports(actor));
            }
            case "Requests" -> {
                model.addAttribute("names", accounts.namesForAdmin(actor));
                model.addAttribute("services", services.forAdmin(actor));
                model.addAttribute("bookings", schedule.staffBookings(actor));
            }
            case "Activities" -> model.addAttribute("activities", community.posts(Kind.ACTIVITY));
            case "Jobs" ->
                    model.addAttribute(
                            "jobs",
                            community.posts(Kind.JOB).stream()
                                    .filter(p -> p.publisher() == actor.accountId())
                                    .toList());
            case "Applications" ->
                    model.addAttribute("applications", community.applications(actor));
            case "Transparency" -> {
                model.addAttribute("phases", CommunityRepository.PHASES);
                model.addAttribute("projects", community.posts(Kind.PROJECT));
                model.addAttribute("budgets", community.posts(Kind.BUDGET));
                model.addAttribute("finances", community.posts(Kind.FINANCE));
            }
            case "Announcements" -> model.addAttribute("notices", community.notices());
            case "Suggestions" -> model.addAttribute("suggestions", community.suggestions(actor));
        }
        return "staff";
    }

    @PostMapping("/admin/days")
    public String day(
            Principal user,
            @RequestParam LocalDate date,
            @RequestParam boolean open,
            RedirectAttributes flash) {
        var admin = accounts.signedIn(user);
        if (open) schedule.openDay(admin, date);
        else schedule.closeDay(admin, date);
        return done(
                flash,
                "Appointments",
                open ? "Date opened for booking." : "Date closed for new bookings.");
    }

    @PostMapping("/admin/bookings/{id}")
    public String booking(
            Principal user,
            @PathVariable UUID id,
            @RequestParam Request.Status next,
            @RequestParam(defaultValue = "") String reason,
            RedirectAttributes flash) {
        schedule.decide(accounts.signedIn(user), id, next, decisionReason(next, reason));
        return done(flash, "Appointments", "Document request updated.");
    }

    @PostMapping("/admin/requests/{id}")
    public String service(
            Principal user,
            @PathVariable UUID id,
            @RequestParam Request.Status next,
            @RequestParam(defaultValue = "") String reason,
            RedirectAttributes flash) {
        services.decide(accounts.signedIn(user), id, next, decisionReason(next, reason));
        return done(flash, "Requests", "Service request updated.");
    }

    private String decisionReason(Request.Status next, String reason) {
        if (reason.length() > 1000)
            throw new IllegalArgumentException("Use up to 1,000 characters for the reason.");
        return next == Request.Status.DECLINED ? reason : null;
    }

    @PostMapping("/admin/reports/{id}")
    public String report(
            Principal user,
            @PathVariable long id,
            @RequestParam Report.Status next,
            RedirectAttributes flash) {
        var report =
                reports.find(id)
                        .orElseThrow(() -> new IllegalArgumentException("Report not found."));
        report.changeStatusTo(accounts.signedIn(user), next);
        return done(flash, "Reports", "Report #" + id + " is " + next.getLabel() + ".");
    }

    @PostMapping("/sk/activities")
    public String activity(
            Principal user,
            @RequestParam UUID key,
            @RequestParam String title,
            @RequestParam String details,
            @RequestParam String place,
            @RequestParam LocalDateTime start,
            @RequestParam LocalDateTime end,
            RedirectAttributes flash) {
        community.activity(accounts.signedIn(user), key, title, details, place, start, end);
        return done(flash, "Activities", "Activity published to SK Platform.");
    }

    @PostMapping("/besu/jobs")
    public String job(
            Principal user,
            @RequestParam UUID key,
            @RequestParam String title,
            @RequestParam String details,
            @RequestParam String place,
            @RequestParam LocalDate deadline,
            RedirectAttributes flash) {
        community.job(accounts.signedIn(user), key, title, details, place, deadline);
        return done(flash, "Jobs", "Job published to the resident Jobs page.");
    }

    @PostMapping("/besu/jobs/{id}/close")
    public String close(Principal user, @PathVariable long id, RedirectAttributes flash) {
        community.closeJob(accounts.signedIn(user), id);
        return done(flash, "Jobs", "Job closed to new applications.");
    }

    @PostMapping("/besu/applications")
    public String review(
            Principal user,
            @RequestParam long job,
            @RequestParam long resident,
            @RequestParam String status,
            RedirectAttributes flash) {
        community.review(accounts.signedIn(user), job, resident, status);
        return done(flash, "Applications", "Application updated.");
    }

    @PostMapping("/admin/transparency")
    public String publish(
            Principal user,
            @RequestParam UUID key,
            @RequestParam Kind kind,
            @RequestParam String title,
            @RequestParam String details,
            @RequestParam(defaultValue = "") String phase,
            @RequestParam(defaultValue = "") String amount,
            @RequestParam(defaultValue = "") String period,
            RedirectAttributes flash) {
        community.transparency(
                accounts.signedIn(user), key, kind, title, details, phase, amount, period);
        return done(flash, "Transparency", "Published to Transparency.");
    }

    @PostMapping("/admin/projects/{id}")
    public String project(
            Principal user,
            @PathVariable long id,
            @RequestParam String phase,
            RedirectAttributes flash) {
        community.projectStatus(accounts.signedIn(user), id, phase);
        return done(flash, "Transparency", "Project status updated.");
    }

    @PostMapping("/admin/announcements")
    public String announce(
            Principal user,
            @RequestParam UUID key,
            @RequestParam String title,
            @RequestParam String summary,
            @RequestParam String details,
            RedirectAttributes flash) {
        community.announce(accounts.signedIn(user), key, title, summary, details);
        return done(flash, "Announcements", "Announcement published on Home.");
    }

    private String done(RedirectAttributes flash, String tab, String message) {
        flash.addFlashAttribute("message", message);
        return "redirect:/staff?tab=" + tab;
    }
}
