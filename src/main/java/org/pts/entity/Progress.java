package org.pts.entity;

// Plain model returned by our API. Not stored anywhere.
public class Progress {
    private String courseSlug;
    private int completedLessons;
    private int totalLessons;
    private int percentComplete;

    public Progress(String courseSlug, int completedLessons, int totalLessons, int percentComplete) {
        this.courseSlug = courseSlug;
        this.completedLessons = completedLessons;
        this.totalLessons = totalLessons;
        this.percentComplete = percentComplete;
    }

    public String getCourseSlug() {
        return courseSlug;
    }

    public int getCompletedLessons() {
        return completedLessons;
    }

    public int getTotalLessons() {
        return totalLessons;
    }

    public int getPercentComplete() {
        return percentComplete;
    }
}
