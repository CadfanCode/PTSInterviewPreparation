package org.pts.controller;

import org.pts.entity.Progress;
import org.pts.service.ProgressService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;

@RestController
@RequestMapping("/api")
public class ProgressController {
    private final ProgressService progressService;

    public ProgressController(ProgressService progressService) {
        this.progressService = progressService;
    }

    @GetMapping("/progress/{courseSlug}")
    public ResponseEntity<Progress> getProgress(@PathVariable String courseSlug,
                                                @RequestHeader("X-Session-Cookie") String cookie) {
        try {
            return ResponseEntity.ok(progressService.getProgress(courseSlug, cookie));
        } catch (HttpClientErrorException e) {
            return ResponseEntity.status(e.getStatusCode()).build();
        }
    }
}
