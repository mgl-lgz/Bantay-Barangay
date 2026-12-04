package cachemebaby.example.demo.account;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
class DashboardSignInTest {
    @TempDir static Path directory;
    @Autowired MockMvc browser;
    @Autowired AccountRepository accounts;

    @DynamicPropertySource
    static void testAccounts(DynamicPropertyRegistry settings) {
        settings.add("bantay.appointments.database", () -> directory.resolve("sign-in.db").toString());
        for (int id = 1; id <= 5; id++) {
            String password = "test-password-" + id;
            settings.add("bantay.demo.password." + id, () -> password);
        }
    }

    @ParameterizedTest
    @CsvSource({"1,admin", "2,home", "3,home", "4,besu", "5,sk"})
    void signInOpensDashboardForSavedRole(long id, String path) throws Exception {
        var result = browser.perform(formLogin().user(Long.toString(id)).password("test-password-" + id))
                .andExpect(redirectedUrl("/api/dashboard")).andReturn();
        var session = (MockHttpSession) result.getRequest().getSession(false);
        browser.perform(get("/api/dashboard").session(session)).andExpect(redirectedUrl("/api/dashboard/" + path));
        Account account = accounts.findById(id).orElseThrow();
        browser.perform(get("/api/dashboard/" + path).session(session))
                .andExpect(status().isOk()).andExpect(jsonPath("$.role").value(account.role().name()))
                .andExpect(jsonPath("$.message").value("Welcome, " + account.fullName() + "!"));
        String otherDashboard = path.equals("admin") ? "sk" : "admin";
        browser.perform(get("/api/dashboard/" + otherDashboard).session(session)).andExpect(status().isForbidden());
    }

    @Test
    void wrongPasswordGuestAndSignOut() throws Exception {
        browser.perform(get("/api/status")).andExpect(status().isOk());
        browser.perform(get("/api/dashboard/sk")).andExpect(redirectedUrlPattern("**/login"));
        browser.perform(formLogin().user("5").password("incorrect"))
                .andExpect(redirectedUrl("/login?error")).andExpect(unauthenticated());
        var result = browser.perform(formLogin().user("5").password("test-password-5")).andReturn();
        var session = (MockHttpSession) result.getRequest().getSession(false);
        browser.perform(post("/logout").session(session).with(csrf()))
                .andExpect(redirectedUrl("/login")).andExpect(unauthenticated());
        assertTrue(session.isInvalid());
    }
}
