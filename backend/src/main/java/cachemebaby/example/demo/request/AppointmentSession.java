package cachemebaby.example.demo.request;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public enum AppointmentSession {
    MORNING("Morning"), AFTERNOON("Afternoon");

    private final String label;

    AppointmentSession(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    // Home and the booking calendar use these boundaries to tell when a session has ended in Manila.
    LocalDateTime startsOn(LocalDate date) {
        return this == MORNING ? date.atStartOfDay() : date.atTime(LocalTime.NOON);
    }

    LocalDateTime endsOn(LocalDate date) {
        return this == MORNING ? date.atTime(LocalTime.NOON) : date.plusDays(1).atStartOfDay();
    }

    static AppointmentSession at(LocalDateTime time) {
        return time.toLocalTime().isBefore(LocalTime.NOON) ? MORNING : AFTERNOON;
    }
}
