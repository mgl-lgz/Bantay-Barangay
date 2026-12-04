package cachemebaby.example.demo.account;

import java.nio.file.Path;
import java.util.UUID;
import cachemebaby.example.demo.report.ReportRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
class DashboardSignInTest {
    @TempDir static Path directory;
    @Autowired MockMvc browser;
    @Autowired AccountRepository accounts;
    @Autowired ReportRepository reports;

    @DynamicPropertySource
    static void testAccounts(DynamicPropertyRegistry settings) {
        settings.add("bantay.appointments.database", () -> directory.resolve("sign-in.db").toString());
        settings.add("bantay.reports.attachment-directory", () -> directory.resolve("media").toString());
        for (int id = 1; id <= 5; id++) {
            String password = "test-password-" + id;
            settings.add("bantay.demo.password." + id, () -> password);
        }
    }

    @ParameterizedTest
    @CsvSource({"1,admin", "2,home", "3,home", "4,besu", "5,sk"})
    void signInOpensDashboardForSavedRole(long id, String path) throws Exception {
        var result = browser.perform(formLogin().user(Long.toString(id)).password("test-password-" + id))
                .andExpect(redirectedUrl("/")).andReturn();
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

    private MockHttpSession signIn(DemoLogins demo) throws Exception {
        var result = browser.perform(formLogin().user(demo.email()).password(demo.password()))
                .andExpect(redirectedUrl("/")).andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    @Test
    void demoEmailsOpenTheMatchingPortalAndStaffAppointmentPermissions() throws Exception {
        for (DemoLogins demo : DemoLogins.ALL) {
            var session = signIn(demo);
            boolean resident = accounts.findById(demo.id()).orElseThrow().role() == Account.Role.RESIDENT;
            browser.perform(get("/").session(session))
                    .andExpect(redirectedUrl(resident ? "/resident/home" : "/staff"));
            if (demo.id() != 1) {
                browser.perform(post("/staff/admin/days").session(session).with(csrf())
                                .param("date", "2099-06-10").param("open", "true"))
                        .andExpect(status().isForbidden());
            }
            if (!resident) {
                browser.perform(get("/staff").session(session).param("tab", "Appointments"))
                        .andExpect(status().isOk()).andExpect(content().string(containsString("Session availability")));
            }
        }
    }

    @Test
    void retryingReportSubmissionKeepsOneAttachmentVisibleOnlyToOwnerAndAdmin() throws Exception {
        var andrei = signIn(DemoLogins.ALL.getFirst());
        String key = UUID.randomUUID().toString();
        byte[] bytes = {(byte) 0x89, 'P', 'N', 'G', 13, 10, 26, 10};
        for (int attempt = 0; attempt < 2; attempt++) {
            var photo = new MockMultipartFile("media", "street.png", "image/png", bytes);
            browser.perform(multipart("/resident/reports").file(photo).session(andrei).with(csrf())
                            .param("key", key).param("category", "WASTE_MANAGEMENT").param("severity", "MEDIUM")
                            .param("location", "Purok 2").param("description", "Missed collection"))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("Submitted"));
        }
        var saved = reports.reportsFor(accounts.findById(2).orElseThrow());
        assertEquals(1, saved.size());
        try (var files = java.nio.file.Files.list(directory.resolve("media"))) {
            assertEquals(1, files.count());
        }
        String media = "/media/reports/" + saved.getFirst().reportId();
        browser.perform(get(media).session(andrei)).andExpect(status().isOk()).andExpect(content().bytes(bytes));
        browser.perform(get(media).session(signIn(DemoLogins.ALL.get(1)))).andExpect(status().isNotFound());
        browser.perform(get(media).session(signIn(DemoLogins.ALL.getLast()))).andExpect(status().isOk());
    }
}
