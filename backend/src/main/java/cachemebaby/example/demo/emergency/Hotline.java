package cachemebaby.example.demo.emergency;

public class Hotline {
    private final String officeName;
    private final String phoneNumber;

    public Hotline(String officeName, String phoneNumber) {
        if (officeName == null || officeName.isBlank()) {
            throw new IllegalArgumentException("Office name is required.");
        }
        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException("Phone number is required.");
        }

        this.officeName = officeName.strip();
        this.phoneNumber = phoneNumber.strip();
    }

    public String officeName() {
        return officeName;
    }

    public String phoneNumber() {
        return phoneNumber;
    }
}
