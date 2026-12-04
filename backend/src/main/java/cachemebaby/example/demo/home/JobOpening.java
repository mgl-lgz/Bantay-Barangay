package cachemebaby.example.demo.home;

import cachemebaby.example.demo.account.Account;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class JobOpening {
    private final long publisherId;
    private final String title;
    private final String description;
    private final Set<Long> applicantIds = new LinkedHashSet<>();
    private boolean open = true;

    public JobOpening(Account coordinator, String title, String description) {
        requireCoordinator(coordinator);
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Job title is required.");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Job description is required.");
        }

        this.publisherId = coordinator.accountId();
        this.title = title.strip();
        this.description = description.strip();
    }

    // Returns false if this resident has already applied to this opening.
    public synchronized boolean apply(Account resident) {
        if (resident == null || resident.role() != Account.Role.RESIDENT) {
            throw new IllegalArgumentException("A resident account is required to apply.");
        }
        if (!open) {
            throw new IllegalStateException("This job opening is closed.");
        }
        return applicantIds.add(resident.accountId());
    }

    public synchronized void close(Account coordinator) {
        requireCoordinator(coordinator);
        open = false;
    }

    public synchronized List<Long> applicantIds(Account coordinator) {
        requireCoordinator(coordinator);
        return List.copyOf(applicantIds);
    }

    private static void requireCoordinator(Account account) {
        if (account == null || account.role() != Account.Role.BESU) {
            throw new IllegalArgumentException("A BESU coordinator account is required.");
        }
    }

    public long publisherId() {
        return publisherId;
    }

    public String title() {
        return title;
    }

    public String description() {
        return description;
    }

    public synchronized boolean isOpen() {
        return open;
    }
}
