package cachemebaby.example.demo.account;

import java.util.List;

public final class About {
    public record Author(String displayName, String contribution, String photoPath) {
        public Author(String displayName, String contribution) {
            this(displayName, contribution, "");
        }

        public Author {
            photoPath = photoPath == null ? "" : photoPath.strip();
        }
    }

    // Set the third value to the author's photo path when their picture is available.
    private static final List<Author> AUTHORS = List.of(
            new Author("@mgl-lgz", "Backend and database", ""),
            new Author("@butiongiya", "UI and Documentation", ""),
            new Author("@dnvc0", "Staff dashboard and testing", "")
    );

    private About() {}

    public static List<Author> authors() {
        return AUTHORS;
    }
}
