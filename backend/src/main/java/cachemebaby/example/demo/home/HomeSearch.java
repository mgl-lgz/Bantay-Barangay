package cachemebaby.example.demo.home;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HomeSearch {
    public record Results(List<SkActivity> activities, List<JobOpening> jobs,
                          List<BarangayGuide.Topic> guideTopics, List<Transparency.Post> transparencyPosts) {}

    public static Results search(String query, List<SkActivity> activities, List<JobOpening> jobs,
                                 Transparency transparency) {
        if (query == null || query.isBlank()) {
            return new Results(List.of(), List.of(), List.of(), List.of());
        }
        String keyword = query.strip().toLowerCase(Locale.ROOT);
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Manila"));

        List<SkActivity> matchingActivities = new ArrayList<>();
        for (SkActivity activity : activities) {
            if (activity.statusAt(now) != SkActivity.Status.FINISHED && matches(keyword, activity.title(), "SK Activities")) {
                matchingActivities.add(activity);
            }
        }

        List<JobOpening> matchingJobs = new ArrayList<>();
        for (JobOpening job : jobs) {
            if (job.isOpen() && matches(keyword, job.title(), job.description(), "BESU Jobs")) {
                matchingJobs.add(job);
            }
        }

        List<BarangayGuide.Topic> matchingTopics = new ArrayList<>();
        for (BarangayGuide.Topic topic : BarangayGuide.Topic.values()) {
            if (matches(keyword, topic.getLabel(), "Barangay Guide")) {
                matchingTopics.add(topic);
            }
        }

        List<Transparency.Post> matchingPosts = new ArrayList<>();
        for (Transparency.Category category : Transparency.Category.values()) {
            for (Transparency.Post post : transparency.postsIn(category)) {
                if (matches(keyword, post.title(), post.details(), category.getLabel(), "Transparency")) {
                    matchingPosts.add(post);
                }
            }
        }

        return new Results(List.copyOf(matchingActivities), List.copyOf(matchingJobs),
                List.copyOf(matchingTopics), List.copyOf(matchingPosts));
    }

    private static boolean matches(String keyword, String... fields) {
        for (String field : fields) {
            if (field.toLowerCase(Locale.ROOT).contains(keyword)) {
                return true;
            }
        }
        return false;
    }
}
