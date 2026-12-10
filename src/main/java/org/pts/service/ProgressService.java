package org.pts.service;

import org.pts.entity.Progress;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ProgressService {

    private static final String INTRO_NOTE = "introduktion";

    private final SkepparKlarClient client;

    public ProgressService(SkepparKlarClient client) {
        this.client = client;
    }

    public Progress getProgress(String courseSlug, String cookie) {
        SkepparKlarClient.Course course = client.fetchCourse(courseSlug, cookie);
        List<SkepparKlarClient.LessonProgress> progressList = client.fetchProgress(cookie);

        // A set means a lesson that appears twice is still only counted once
        Set<String> doneIds = new HashSet<>();
        for (SkepparKlarClient.LessonProgress lp : progressList) {
            doneIds.add(lp.lessonId());
        }

        int total = 0;
        int completed = 0;
        for (SkepparKlarClient.Module module : course.modules()) {
            for (SkepparKlarClient.Lesson lesson : module.lessons()) {
                if (INTRO_NOTE.equals(lesson.extraNote())) {
                    continue;
                }
                total++;
                if (doneIds.contains(lesson.id())) {
                    completed++;
                }
            }
        }

        return new Progress(courseSlug, completed, total, calculatePercent(completed, total));
    }

    // Same rounding as the site: 100 * completed / total, rounded half up
    private int calculatePercent(int completed, int total) {
        if (total == 0) {
            return 0;
        }
        return (200 * completed + total) / (2 * total);
    }
}
