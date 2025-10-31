package com.majorproject.socialmediaanalytics.service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;
import java.net.URL;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

import com.majorproject.socialmediaanalytics.dto.AnalyticsSummary;
import com.majorproject.socialmediaanalytics.model.Post;

@Service
public class AnalyticsService {

    private final PostService postService;

    public AnalyticsService(PostService postService) {
        this.postService = postService;
    }

    // === Build dashboard summary ===
    public AnalyticsSummary buildSummary() {
        List<Post> posts = postService.findAll();

        long totalPosts = posts.size();
        long totalLikes = posts.stream().mapToLong(p -> p.getLikes() == null ? 0L : p.getLikes()).sum();
        long totalShares = posts.stream().mapToLong(p -> p.getShares() == null ? 0L : p.getShares()).sum();

        double avgLikes = totalPosts == 0 ? 0.0 : ((double) totalLikes) / totalPosts;
        double avgShares = totalPosts == 0 ? 0.0 : ((double) totalShares) / totalPosts;

        Map<String, Long> postsPerPlatform = posts.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getPlatform() == null ? "UNKNOWN" : p.getPlatform().toLowerCase(),
                        Collectors.counting()));

        return new AnalyticsSummary(
                totalPosts,
                totalLikes,
                totalShares,
                round(avgLikes, 2),
                round(avgShares, 2),
                postsPerPlatform);
    }

    private double round(double value, int places) {
        if (places < 0) throw new IllegalArgumentException();
        long factor = (long) Math.pow(10, places);
        return Math.round(value * factor) / (double) factor;
    }

    // === Get top posts by metric ===
    public List<Post> getTopPosts(String metric, int limit) {
        List<Post> allPosts = postService.findAll();

        java.util.Comparator<Post> comparator;
        switch (metric.toLowerCase()) {
            case "shares":
                comparator = java.util.Comparator.comparing(Post::getShares);
                break;
            case "likes":
            default:
                comparator = java.util.Comparator.comparing(Post::getLikes);
                break;
        }

        return allPosts.stream()
                .sorted(comparator.reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    // === NEW: Fetch Reddit posts dynamically ===
   public List<Post> fetchPostsFromReddit(String topic) {
    List<Post> posts = new ArrayList<>();
    String urlString = "https://www.reddit.com/search.json?q=" + topic + "&limit=10";

    try {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("User-Agent", "Mozilla/5.0");

        if (conn.getResponseCode() == 200) {
            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String inputLine;
            StringBuilder response = new StringBuilder();
            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            in.close();

            JSONObject json = new JSONObject(response.toString());
        
            JSONArray children = json.getJSONObject("data").getJSONArray("children");

            java.util.Random random = new java.util.Random();

            for (int i = 0; i < children.length(); i++) {
                JSONObject postData = children.getJSONObject(i).getJSONObject("data");

                String author = postData.optString("author", "unknown");
                String title = postData.optString("title", "");
                String content = postData.optString("selftext", "");
                Long likes = postData.optLong("ups", random.nextInt(500));
                Long shares = postData.optLong("num_comments", random.nextInt(100));

                // --- Sentiment Detection (basic)
                String text = (title + " " + content).toLowerCase();
                String sentiment;
                if (text.contains("good") || text.contains("love") || text.contains("amazing") || text.contains("great")) {
                    sentiment = "Positive";
                } else if (text.contains("bad") || text.contains("hate") || text.contains("terrible") || text.contains("worst")) {
                    sentiment = "Negative";
                } else {
                    sentiment = "Neutral";
                }

                posts.add(new Post(null, author, title, "Reddit", likes, shares, sentiment));
            }
        } else {
            System.out.println("⚠️ Reddit API response code: " + conn.getResponseCode());
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return posts;
}

}
