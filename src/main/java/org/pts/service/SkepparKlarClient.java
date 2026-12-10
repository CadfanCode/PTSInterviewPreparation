package org.pts.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class SkepparKlarClient {

    private final RestClient restClient;

    public SkepparKlarClient(RestClient.Builder builder, @Value("${skepparklar.base-url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    // Shapes of the JSON that skepparklar.se sends (unknown fields are ignored)
    public record Lesson(String id, String extraNote) {
    }

    public record Module(String id, List<Lesson> lessons) {
    }

    public record Course(String slug, String title, List<Module> modules) {
    }

    public record LessonProgress(String lessonId, Integer scorePercent) {
    }

    public record ProgressList(List<LessonProgress> lessons) {
    }

    public Course fetchCourse(String slug, String cookie) {
        return restClient.get()
                .uri("/api/courses/{slug}", slug)
                .accept(MediaType.APPLICATION_JSON)
                .header("Cookie", cookie)
                .retrieve()
                .body(Course.class);
    }

    public List<LessonProgress> fetchProgress(String cookie) {
        ProgressList response = restClient.get()
                .uri("/api/progress")
                .accept(MediaType.APPLICATION_JSON)
                .header("Cookie", cookie)
                .retrieve()
                .body(ProgressList.class);

        if (response == null || response.lessons() == null) {
            return List.of();
        }
        return response.lessons();
    }
}
