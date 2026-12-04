package cachemebaby.example.demo.home;

import cachemebaby.example.demo.account.Account;
import java.time.LocalDateTime;
import java.time.ZoneId;

public class SkActivity {
    public enum Status {
        UPCOMING,
        ONGOING,
        FINISHED
    }

    private final long publisherId;
    private final String title;
    private final LocalDateTime startsAt;
    private final LocalDateTime endsAt;

    // Activity schedules use local time in the barangay (Asia/Manila).
    public SkActivity(Account publisher, String title, LocalDateTime startsAt, LocalDateTime endsAt) {
        if (publisher == null || publisher.role() != Account.Role.SK) {
            throw new IllegalArgumentException("An SK account is required to publish an activity.");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Activity title is required.");
        }
        if (startsAt == null || endsAt == null || !endsAt.isAfter(startsAt)) {
            throw new IllegalArgumentException("Provide a start time and a later end time.");
        }

        this.publisherId = publisher.accountId();
        this.title = title.strip();
        this.startsAt = startsAt;
        this.endsAt = endsAt;
    }

    public Status status() {
        return statusAt(LocalDateTime.now(ZoneId.of("Asia/Manila")));
    }

    public Status statusAt(LocalDateTime time) {
        if (time.isBefore(startsAt)) {
            return Status.UPCOMING;
        }
        if (time.isBefore(endsAt)) {
            return Status.ONGOING;
        }
        return Status.FINISHED;
    }

    public long publisherId() {
        return publisherId;
    }

    public String title() {
        return title;
    }

    public LocalDateTime startsAt() {
        return startsAt;
    }

    public LocalDateTime endsAt() {
        return endsAt;
    }
}
