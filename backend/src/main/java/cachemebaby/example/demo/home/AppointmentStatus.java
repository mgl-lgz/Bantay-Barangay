package cachemebaby.example.demo.home;

import cachemebaby.example.demo.account.Account;
import cachemebaby.example.demo.request.DocumentAppointment;
import cachemebaby.example.demo.request.DocumentAppointment.Status;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

// Build this view from the current bookings each time the resident opens Home.
public class AppointmentStatus {
    private final DocumentAppointment nextAppointment;
    private final List<DocumentAppointment> needsRescheduling;

    public AppointmentStatus(Account resident, List<DocumentAppointment> appointments) {
        this(resident, appointments, LocalDateTime.now(ZoneId.of("Asia/Manila")));
    }

    AppointmentStatus(Account resident, List<DocumentAppointment> appointments, LocalDateTime now) {
        if (resident == null || resident.role() != Account.Role.RESIDENT) {
            throw new IllegalArgumentException("A resident account is required to view appointments.");
        }

        DocumentAppointment next = null;
        List<DocumentAppointment> alerts = new ArrayList<>();
        for (DocumentAppointment appointment : appointments) {
            if (appointment.residentId() != resident.accountId()) {
                continue;
            }
            Status status = appointment.status();
            if (status == Status.NEEDS_RESCHEDULING) {
                alerts.add(appointment);
            } else if (status == Status.CONFIRMED && appointment.endsAt().isAfter(now)) {
                if (next == null || appointment.startsAt().isBefore(next.startsAt())) {
                    next = appointment;
                }
            }
        }

        alerts.sort(Comparator.comparing(DocumentAppointment::startsAt));
        this.nextAppointment = next;
        this.needsRescheduling = List.copyOf(alerts);
    }

    public Optional<DocumentAppointment> nextAppointment() {
        return Optional.ofNullable(nextAppointment);
    }

    public List<DocumentAppointment> needsRescheduling() {
        return needsRescheduling;
    }

    public Optional<String> requestPrompt() {
        if (nextAppointment == null && needsRescheduling.isEmpty()) {
            return Optional.of("What document would you like to request?");
        }
        return Optional.empty();
    }
}
