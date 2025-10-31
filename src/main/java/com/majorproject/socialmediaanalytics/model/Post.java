package com.majorproject.socialmediaanalytics.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;
    private String content;
    private String platform;
    private Long likes;
    private Long shares;
    private String sentiment;

    // ✅ REQUIRED: No-args constructor (for Hibernate)
    public Post() {}

    // ✅ Optional: All-args constructor
    public Post(Long id, String username, String content, String platform, Long likes, Long shares, String sentiment) {
        this.id = id;
        this.username = username;
        this.content = content;
        this.platform = platform;
        this.likes = likes;
        this.shares = shares;
        this.sentiment = sentiment;
    }

    // ✅ Getters and setters for all fields
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }

    public Long getLikes() { return likes; }
    public void setLikes(Long likes) { this.likes = likes; }

    public Long getShares() { return shares; }
    public void setShares(Long shares) { this.shares = shares; }

    public String getSentiment() { return sentiment; }
    public void setSentiment(String sentiment) { this.sentiment = sentiment; }
}
