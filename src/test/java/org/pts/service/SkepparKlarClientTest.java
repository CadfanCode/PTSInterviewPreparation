package org.pts.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class SkepparKlarClientTest {

    private MockRestServiceServer server;
    private SkepparKlarClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        client = new SkepparKlarClient(builder, "http://site.test");
    }

    @Test
    void fetchCourseSendsCookieAndParsesModules() {
        String json = """
                {"slug":"forarintyg","title":"Förarintyg","somethingNew":123,
                 "modules":[{"id":"m1","title":"x","lessons":[
                   {"id":"l1","title":"Intro","extraNote":"introduktion"},
                   {"id":"l2","title":"Two"}]}]}""";
        server.expect(requestTo("http://site.test/api/courses/forarintyg"))
                .andExpect(header("Cookie", "sid=abc"))
                .andExpect(header("Accept", "application/json"))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

        SkepparKlarClient.Course course = client.fetchCourse("forarintyg", "sid=abc");

        assertEquals("forarintyg", course.slug());
        assertEquals(2, course.modules().get(0).lessons().size());
        assertEquals("introduktion", course.modules().get(0).lessons().get(0).extraNote());
        server.verify();
    }

    @Test
    void fetchProgressParsesLessons() {
        server.expect(requestTo("http://site.test/api/progress"))
                .andExpect(header("Cookie", "sid=abc"))
                .andRespond(withSuccess("{\"lessons\":[{\"lessonId\":\"l2\",\"scorePercent\":80,\"extra\":1}]}",
                        MediaType.APPLICATION_JSON));

        List<SkepparKlarClient.LessonProgress> result = client.fetchProgress("sid=abc");

        assertEquals(1, result.size());
        assertEquals("l2", result.get(0).lessonId());
        assertEquals(80, result.get(0).scorePercent());
    }

    @Test
    void fetchProgressWithNullLessonsGivesEmptyList() {
        server.expect(requestTo("http://site.test/api/progress"))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        assertEquals(List.of(), client.fetchProgress("sid=abc"));
    }

    @Test
    void unauthorizedThrowsHttpClientErrorException() {
        server.expect(requestTo("http://site.test/api/progress"))
                .andRespond(withStatus(HttpStatus.UNAUTHORIZED));

        HttpClientErrorException e = assertThrows(HttpClientErrorException.class, () -> client.fetchProgress("bad"));
        assertEquals(401, e.getStatusCode().value());
    }
}
