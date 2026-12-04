package cachemebaby.example.demo.home;

import cachemebaby.example.demo.account.Account;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

public class Transparency {
    public enum Category {
        FINANCIAL_REPORTS("Financial Reports"),
        PEOPLES_BUDGET("People's Budget"),
        PROJECTS("Projects");

        private final String label;

        Category(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    // Each post keeps the details and the name of the official who published it.
    public record Post(Category category, String title, String details, long publisherId,
                       String publisherName, LocalDateTime publishedAt) {}

    private final Deque<Post> posts = new ArrayDeque<>();

    public synchronized Post publish(Account official, Category category, String title, String details) {
        if (official == null || official.role() != Account.Role.OFFICIAL_ADMIN) {
            throw new IllegalArgumentException("A barangay official account is required to publish.");
        }
        if (category == null) {
            throw new IllegalArgumentException("Choose a transparency category.");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Post title is required.");
        }
        if (details == null || details.isBlank()) {
            throw new IllegalArgumentException("Post details are required.");
        }

        Post post = new Post(category, title.strip(), details.strip(), official.accountId(),
                official.fullName(), LocalDateTime.now(ZoneId.of("Asia/Manila")));
        posts.addFirst(post);
        return post;
    }

    public synchronized List<Post> postsIn(Category category) {
        if (category == null) {
            throw new IllegalArgumentException("Choose a transparency category.");
        }
        return posts.stream()
                .filter(post -> post.category() == category)
                .toList();
    }
}
