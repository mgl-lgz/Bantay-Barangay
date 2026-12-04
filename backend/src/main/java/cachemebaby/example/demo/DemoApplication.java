package cachemebaby.example.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import cachemebaby.example.demo.account.AccountRepository;
import cachemebaby.example.demo.account.DemoLogins;
import cachemebaby.example.demo.report.ReportAttachmentStorage;
import cachemebaby.example.demo.report.ReportRepository;
import cachemebaby.example.demo.request.AppointmentSchedule;
import java.nio.file.Path;

@SpringBootApplication
public class DemoApplication {

    @Bean
    AccountRepository accountRepository(@Value("${bantay.appointments.database}") String databaseFile) {
        return new AccountRepository(Path.of(databaseFile));
    }

    @Bean
    @Profile("local")
    CommandLineRunner loadSampleProfiles(AccountRepository accounts, Environment settings, PasswordEncoder passwords,
                                         cachemebaby.example.demo.home.CommunityRepository community) {
        return args -> {
            accounts.addSampleProfiles();
            community.addSamples();
            for (var demo : DemoLogins.ALL) {
                if (accounts.demoLogin(demo.email()).isEmpty()) {
                    accounts.addDemoLogin(demo.id(), demo.email(), passwords.encode(demo.password()));
                }
            }
            for (long id = 1; id <= 5; id++) {
                String initialPassword = settings.getProperty("bantay.demo.password." + id);
                if (initialPassword != null && !initialPassword.isBlank() && accounts.passwordHash(id).isEmpty()) {
                    accounts.addInitialPassword(id, passwords.encode(initialPassword));
                }
            }
        };
    }

    @Bean
    AppointmentSchedule appointmentSchedule(@Value("${bantay.appointments.database}") String databaseFile) {
        return new AppointmentSchedule(Path.of(databaseFile));
    }

    @Bean
    ReportRepository reportRepository(@Value("${bantay.appointments.database}") String databaseFile) {
        return new ReportRepository(Path.of(databaseFile));
    }

    @Bean
    ReportAttachmentStorage reportAttachmentStorage(
            @Value("${bantay.reports.attachment-directory}") String directory) {
        return new ReportAttachmentStorage(Path.of(directory));
    }

	public static void main(String[] args) {
		SpringApplication.run(DemoApplication.class, args);
	}

}
