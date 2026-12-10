package org.pts.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.pts.entity.Progress;
import org.pts.service.ProgressService;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.client.HttpClientErrorException;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ProgressControllerTest {

    private ProgressService service;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        service = mock(ProgressService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new ProgressController(service)).build();
    }

    @Test
    void returnsProgressJson() throws Exception {
        when(service.getProgress("forarintyg", "sid=abc")).thenReturn(new Progress("forarintyg", 2, 4, 50));

        mockMvc.perform(get("/api/progress/forarintyg").header("X-Session-Cookie", "sid=abc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseSlug").value("forarintyg"))
                .andExpect(jsonPath("$.completedLessons").value(2))
                .andExpect(jsonPath("$.totalLessons").value(4))
                .andExpect(jsonPath("$.percentComplete").value(50));
    }

    @Test
    void missingHeaderIs400() throws Exception {
        mockMvc.perform(get("/api/progress/forarintyg"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void siteUnauthorizedIs401() throws Exception {
        when(service.getProgress("forarintyg", "bad")).thenThrow(HttpClientErrorException.create(HttpStatus.UNAUTHORIZED, "Unauthorized", null, null, null));

        mockMvc.perform(get("/api/progress/forarintyg").header("X-Session-Cookie", "bad"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void siteNotFoundIs404() throws Exception {
        when(service.getProgress("nope", "sid=abc")).thenThrow(HttpClientErrorException.create(HttpStatus.NOT_FOUND, "Not Found", null, null, null));

        mockMvc.perform(get("/api/progress/nope").header("X-Session-Cookie", "sid=abc"))
                .andExpect(status().isNotFound());
    }
}
