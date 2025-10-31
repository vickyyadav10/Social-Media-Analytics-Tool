package com.majorproject.socialmediaanalytics.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.majorproject.socialmediaanalytics.dto.AnalyticsSummary;
import com.majorproject.socialmediaanalytics.model.Post;
import com.majorproject.socialmediaanalytics.service.AnalyticsService;

@RestController
@RequestMapping("/analytics")
@CrossOrigin(origins = "*")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    // === Existing endpoint ===
    @GetMapping("/summary")
    public ResponseEntity<AnalyticsSummary> getSummary() {
        AnalyticsSummary summary = analyticsService.buildSummary();
        return ResponseEntity.ok(summary);
    }

    // === New Reddit search endpoint ===
    @GetMapping("/reddit/{topic}")
    public ResponseEntity<List<Post>> getRedditPosts(@PathVariable String topic) {
        List<Post> posts = analyticsService.fetchPostsFromReddit(topic);
        return ResponseEntity.ok(posts);
    }
}
