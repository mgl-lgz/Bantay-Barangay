package cachemebaby.example.demo.home;

import java.net.URI;

public class BarangayGuide {
    public enum Topic {
        ID_REGISTRATION_AND_LICENSES("ID Registration & Licenses"),
        BENEFITS_AND_CONTRIBUTIONS("Benefits & Contributions");

        private final String label;

        Topic(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    private final URI registrationAndLicensesLink;
    private final URI benefitsAndContributionsLink;

    public BarangayGuide(String registrationAndLicensesUrl, String benefitsAndContributionsUrl) {
        this.registrationAndLicensesLink = readLink(registrationAndLicensesUrl);
        this.benefitsAndContributionsLink = readLink(benefitsAndContributionsUrl);
    }

    public URI linkFor(Topic topic) {
        if (topic == null) {
            throw new IllegalArgumentException("Choose a Barangay Guide topic.");
        }
        return switch (topic) {
            case ID_REGISTRATION_AND_LICENSES -> registrationAndLicensesLink;
            case BENEFITS_AND_CONTRIBUTIONS -> benefitsAndContributionsLink;
        };
    }

    private static URI readLink(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("A guide link is required.");
        }
        URI link = URI.create(value.strip());
        if (!"https".equalsIgnoreCase(link.getScheme()) || link.getHost() == null) {
            throw new IllegalArgumentException("Enter a full HTTPS link for the guide.");
        }
        return link;
    }
}
