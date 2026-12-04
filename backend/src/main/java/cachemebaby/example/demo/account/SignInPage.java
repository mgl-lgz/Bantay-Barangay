package cachemebaby.example.demo.account;

import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

@Controller
public class SignInPage {
    private final Environment environment;

    public SignInPage(Environment environment) {
        this.environment = environment;
    }

    @GetMapping("/login")
    public String login(Principal principal, Model model) {
        if (principal != null) return "redirect:/";
        if (environment.acceptsProfiles(Profiles.of("local")))
            model.addAttribute("demoAccounts", DemoLogins.ALL);
        return "login";
    }

    @GetMapping("/about")
    public String about(Model model, Principal user) {
        model.addAttribute("authors", About.authors());
        model.addAttribute("back", user == null ? "/login" : "/");
        return "about";
    }
}
