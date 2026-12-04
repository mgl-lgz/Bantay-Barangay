package cachemebaby.example.demo.request;

import cachemebaby.example.demo.account.AccountRepository;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.ZoneId;

// Run with the appointmentDemo Gradle task. Each invocation starts a new JVM.
public class AppointmentDemo {
    public static void main(String[] args) {
        var file = Path.of(args[1]);
        var schedule = new AppointmentSchedule(file);
        var accounts = new AccountRepository(file);
        accounts.addSampleProfiles();
        var resident = accounts.findById(2).orElseThrow();
        System.out.println("Practice database: " + file);

        if ("book".equals(args[0]) && schedule.appointmentsFor(resident).isEmpty()) {
            var official = accounts.findById(1).orElseThrow();
            var tomorrow = LocalDate.now(ZoneId.of("Asia/Manila")).plusDays(1);
            schedule.openDay(official, tomorrow);
            var request = Request.forDocument(resident.accountId(),
                    Request.DocumentType.FIRST_TIME_JOB_SEEKER_CERTIFICATE, "For my first job");
            schedule.book(resident, request, tomorrow, AppointmentSession.MORNING);
        }

        var slips = schedule.appointmentsFor(resident);
        if (slips.isEmpty()) {
            System.out.println("No practice booking yet. Run with -PdemoStep=book.");
        }
        for (var slip : slips) {
            System.out.printf("%s | %s | %s | %s | %s%n", slip.bookingDetails().orElseThrow().referenceNumber(),
                    slip.documentName(), slip.date(), slip.session().getLabel(), slip.status().getLabel());
            for (var availability : schedule.sessionsFor(slip.date())) {
                System.out.printf("%s: %d places remaining%n", availability.session().getLabel(), availability.remainingPlaces());
            }
        }
    }
}
