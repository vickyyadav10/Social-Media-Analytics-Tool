package com.majorproject.socialmediaanalytics.dto;
import java.util.Map;
public class AnalyticsSummary {
    private long totalPosts;
    private long totalLikes;
    private long totalShares;
    private double averageLikesPerPost;
    private double averageSharesPerPost;
    private Map<String, Long> postsPerPlatform;

    public AnalyticsSummary() {}

    public AnalyticsSummary(long totalPosts, long totalLikes, long totalShares,
                            double averageLikesPerPost, double averageSharesPerPost,
                            Map<String, Long> postsPerPlatform) {
        this.totalPosts = totalPosts;
        this.totalLikes = totalLikes;
        this.totalShares = totalShares;
        this.averageLikesPerPost = averageLikesPerPost;
        this.averageSharesPerPost = averageSharesPerPost;
        this.postsPerPlatform = postsPerPlatform;
    }

    // getters & setters
    public long getTotalPosts() { return totalPosts; }
    public void setTotalPosts(long totalPosts) { this.totalPosts = totalPosts; }

    public long getTotalLikes() { return totalLikes; }
    public void setTotalLikes(long totalLikes) { this.totalLikes = totalLikes; }

    public long getTotalShares() { return totalShares; }
    public void setTotalShares(long totalShares) { this.totalShares = totalShares; }

    public double getAverageLikesPerPost() { return averageLikesPerPost; }
    public void setAverageLikesPerPost(double averageLikesPerPost) { this.averageLikesPerPost = averageLikesPerPost; }

    public double getAverageSharesPerPost() { return averageSharesPerPost; }
    public void setAverageSharesPerPost(double averageSharesPerPost) { this.averageSharesPerPost = averageSharesPerPost; }

    public Map<String, Long> getPostsPerPlatform() { return postsPerPlatform; }
    public void setPostsPerPlatform(Map<String, Long> postsPerPlatform) { this.postsPerPlatform = postsPerPlatform; }
}
