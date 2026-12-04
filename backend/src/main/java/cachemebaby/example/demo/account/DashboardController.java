package cachemebaby.example.demo.account;

import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class DashboardController {
    private final AccountRepository accounts;

    public DashboardController(AccountRepository accounts) {
        this.accounts = accounts;
    }

    // Every route uses the account from the signed-in session.
    @GetMapping("/")
    public String portal(Principal user) {
        return signedInAccount(user).role() == Account.Role.RESIDENT ? "redirect:/resident/home" : "redirect:/staff";
    }

    @GetMapping("/api/dashboard")
    public String openDashboard(Principal user) {
        Account account = signedInAccount(user);
        return "redirect:/api/dashboard/" + dashboardFor(account.role()).path;
    }

    @GetMapping("/api/dashboard/{path}")
    @ResponseBody
    public Welcome welcome(Principal user, @PathVariable String path) {
        Account account = signedInAccount(user);
        Dashboard dashboard = dashboardFor(account.role());
        if (!dashboard.path.equals(path)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return new Welcome("Welcome, " + account.fullName() + "!", account.role(), dashboard.title, dashboard.sections);
    }

    private Account signedInAccount(Principal user) {
        long accountId = Long.parseLong(user.getName());
        return accounts.findById(accountId).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    public record Welcome(String message, Account.Role role, String dashboard, List<String> sections) {}
    private record Dashboard(String path, String title, List<String> sections) {}

    private static Dashboard dashboardFor(Account.Role role) {
        return switch (role) {
            case RESIDENT -> new Dashboard("home", "Home", List.of("Appointments", "SK Platform", "BESU Jobs", "Transparency"));
            case SK -> new Dashboard("sk", "SK Dashboard", List.of("Activities", "Appointments"));
            case BESU -> new Dashboard("besu", "BESU Dashboard", List.of("Job Openings", "Applications", "Appointments"));
            case OFFICIAL_ADMIN -> new Dashboard("admin", "Admin Dashboard",
                    List.of("Appointments", "Requests", "Reports", "Projects", "People's Budget", "Financial Reports"));
        };
    }
}
