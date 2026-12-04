package cachemebaby.example.demo.account;

public class Account {
    public enum Role {
        RESIDENT,
        OFFICIAL_ADMIN,
        BESU,
        SK
    }

    private final long accountId;
    private final String fullName;
    private final Role role;

    public Account(long accountId, String fullName, Role role) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name is required.");
        }
        if (role == null) {
            throw new IllegalArgumentException("Account role is required.");
        }

        this.accountId = accountId;
        this.fullName = fullName.strip();
        this.role = role;
    }

    public long accountId() {
        return accountId;
    }

    public String fullName() {
        return fullName;
    }

    public Role role() {
        return role;
    }
}
