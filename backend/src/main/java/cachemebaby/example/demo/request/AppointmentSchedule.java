package cachemebaby.example.demo.request;

import cachemebaby.example.demo.account.Account;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;

public class AppointmentSchedule {
    public static final int SESSION_CAPACITY = 100;

    public record SessionAvailability(AppointmentSession session, int remainingPlaces) {
        public boolean isAvailable() {
            return remainingPlaces > 0;
        }
    }

    private final AppointmentRepository repository;
    private final Clock clock;

    public AppointmentSchedule() {
        this(Path.of("data", "bantay-barangay.db"));
    }

    public AppointmentSchedule(Path databaseFile) {
        this(databaseFile, Clock.system(ZoneId.of("Asia/Manila")));
    }

    AppointmentSchedule(Path databaseFile, Clock clock) {
        this.clock = clock.withZone(ZoneId.of("Asia/Manila"));
        this.repository = new AppointmentRepository(databaseFile);
    }

    public void openDay(Account official, LocalDate date) {
        requireOfficial(official);
        if (date == null || date.isBefore(LocalDate.now(clock))) {
            throw new IllegalArgumentException("Choose today or a future date.");
        }
        repository.openDay(official, date);
    }

    public void closeDay(Account official, LocalDate date) {
        requireOfficial(official);
        repository.closeDay(Objects.requireNonNull(date, "Choose a date."));
    }

    public void setDocumentRequirements(Account official, String documentName, List<String> requirements) {
        requireOfficial(official);
        repository.setRequirements(requiredDocumentName(documentName), List.copyOf(requirements));
    }

    public List<LocalDate> availableDates() {
        LocalDateTime now = LocalDateTime.now(clock);
        return repository.openDaysFrom(now.toLocalDate()).stream()
                .filter(day -> day.remaining(AppointmentSession.MORNING, now) > 0
                        || day.remaining(AppointmentSession.AFTERNOON, now) > 0)
                .map(AppointmentRepository.DayCounts::date)
                .toList();
    }

    public record Day(LocalDate date, int morning, int afternoon) {}

    public List<Day> calendar() {
        LocalDateTime now = LocalDateTime.now(clock);
        return repository.openDaysFrom(now.toLocalDate()).stream().map(day -> new Day(day.date(),
                day.remaining(AppointmentSession.MORNING, now), day.remaining(AppointmentSession.AFTERNOON, now))).toList();
    }

    public List<DocumentAppointment> staffBookings(Account admin) {
        requireOfficial(admin);
        return repository.allAppointments();
    }

    public void decide(Account admin, java.util.UUID id, Request.Status next, String reason) {
        requireOfficial(admin);
        repository.byRequest(id).request().changeStatusTo(admin, next, reason);
    }

    public List<SessionAvailability> sessionsFor(LocalDate date) {
        Objects.requireNonNull(date, "Choose a date.");
        LocalDateTime now = LocalDateTime.now(clock);
        var days = repository.openDayCounts(date);
        if (days.isEmpty()) {
            return List.of(new SessionAvailability(AppointmentSession.MORNING, 0), new SessionAvailability(AppointmentSession.AFTERNOON, 0));
        }
        var day = days.getFirst();
        return List.of(
                new SessionAvailability(AppointmentSession.MORNING, day.remaining(AppointmentSession.MORNING, now)),
                new SessionAvailability(AppointmentSession.AFTERNOON, day.remaining(AppointmentSession.AFTERNOON, now)));
    }

    public DocumentAppointment book(Account resident, Request request, LocalDate date, AppointmentSession session) {
        return book(resident, request, null, date, session);
    }

    // The document name can also be supplied for older requests that only recorded the Documents category.
    public DocumentAppointment book(Account resident, Request request, String documentName,
                                                  LocalDate date, AppointmentSession session) {
        requireOwnDocumentRequest(resident, request);
        if (documentName == null) {
            documentName = request.documentType().map(Request.DocumentType::getLabel).orElse(null);
        }
        String name = requiredDocumentName(documentName);
        if (date == null || session == null) {
            throw new IllegalArgumentException("Choose a date and a morning or afternoon session.");
        }

        synchronized (request) {
            DocumentAppointment slip = repository.book(request, name, date, session, clock);
            request.storedIn(repository);
            return slip;
        }
    }

    public List<DocumentAppointment> appointmentsFor(Account resident) {
        requireResident(resident);
        return repository.appointmentsFor(resident.accountId());
    }

    private static void requireOwnDocumentRequest(Account resident, Request request) {
        requireResident(resident);
        if (request == null || request.category() != Request.Category.DOCUMENT || request.residentId() != resident.accountId()) {
            throw new IllegalArgumentException("Choose your own document request.");
        }
    }

    private static void requireResident(Account account) {
        if (account == null || account.role() != Account.Role.RESIDENT) {
            throw new IllegalArgumentException("A resident account is required for personal bookings.");
        }
    }

    private static String requiredDocumentName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Document name is required.");
        }
        return name.strip();
    }

    private static void requireOfficial(Account account) {
        if (account == null || account.role() != Account.Role.OFFICIAL_ADMIN) {
            throw new IllegalArgumentException("A barangay official account is required to manage the appointment schedule.");
        }
    }
}
