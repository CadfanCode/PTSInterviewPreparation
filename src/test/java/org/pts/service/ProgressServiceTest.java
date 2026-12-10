package org.pts.service;

import org.junit.jupiter.api.Test;
import org.pts.entity.Progress;
import org.pts.service.SkepparKlarClient.Course;
import org.pts.service.SkepparKlarClient.Lesson;
import org.pts.service.SkepparKlarClient.LessonProgress;
import org.pts.service.SkepparKlarClient.Module;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ProgressServiceTest {

    private final SkepparKlarClient client = mock(SkepparKlarClient.class);
    private final ProgressService service = new ProgressService(client);

    private Lesson lesson(String id) {
        return new Lesson(id, null);
    }

    private Lesson intro(String id) {
        return new Lesson(id, "introduktion");
    }

    private LessonProgress done(String id) {
        return new LessonProgress(id, 100);
    }

    private Course course(List<Module> modules) {
        return new Course("forarintyg", "Förarintyg", modules);
    }

    private List<Lesson> lessons(int count) {
        List<Lesson> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            list.add(lesson("l" + i));
        }
        return list;
    }

    @Test
    void countsCompletedLessonsAndExcludesIntro() {
        Course course = course(List.of(
                new Module("m1", List.of(intro("intro"), lesson("a"), lesson("b"))),
                new Module("m2", List.of(lesson("c"), lesson("d")))));
        when(client.fetchCourse("forarintyg", "sid=1")).thenReturn(course);
        when(client.fetchProgress("sid=1")).thenReturn(List.of(done("a"), done("c"), done("intro")));

        Progress result = service.getProgress("forarintyg", "sid=1");

        assertEquals("forarintyg", result.getCourseSlug());
        assertEquals(2, result.getCompletedLessons());
        assertEquals(4, result.getTotalLessons());
        assertEquals(50, result.getPercentComplete());
    }

    @Test
    void roundsHalfUp() {
        when(client.fetchCourse("c", "x")).thenReturn(course(List.of(new Module("m", lessons(8)))));
        when(client.fetchProgress("x")).thenReturn(List.of(done("l0")));
        assertEquals(13, service.getProgress("c", "x").getPercentComplete()); // 12.5 -> 13

        when(client.fetchCourse("c", "x")).thenReturn(course(List.of(new Module("m", lessons(3)))));
        assertEquals(33, service.getProgress("c", "x").getPercentComplete());

        when(client.fetchProgress("x")).thenReturn(List.of(done("l0"), done("l1")));
        assertEquals(67, service.getProgress("c", "x").getPercentComplete());
    }

    @Test
    void onlyIntroLessonsGivesZeroPercent() {
        when(client.fetchCourse("c", "x")).thenReturn(course(List.of(new Module("m", List.of(intro("i"))))));
        when(client.fetchProgress("x")).thenReturn(List.of(done("i")));

        Progress result = service.getProgress("c", "x");

        assertEquals(0, result.getTotalLessons());
        assertEquals(0, result.getPercentComplete());
    }

    @Test
    void ignoresDuplicateAndUnknownProgressEntries() {
        when(client.fetchCourse("c", "x")).thenReturn(course(List.of(new Module("m", List.of(lesson("a"), lesson("b"))))));
        when(client.fetchProgress("x")).thenReturn(List.of(done("a"), done("a"), done("zzz")));

        Progress result = service.getProgress("c", "x");

        assertEquals(1, result.getCompletedLessons());
        assertEquals(50, result.getPercentComplete());
    }

    @Test
    void emptyProgressListMeansZeroCompleted() {
        when(client.fetchCourse("c", "x")).thenReturn(course(List.of(new Module("m", List.of(lesson("a"))))));
        when(client.fetchProgress("x")).thenReturn(List.of());

        assertEquals(0, service.getProgress("c", "x").getPercentComplete());
    }
}
