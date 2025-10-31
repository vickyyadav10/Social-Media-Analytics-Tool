package com.majorproject.socialmediaanalytics.service;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.majorproject.socialmediaanalytics.model.Post;
import com.majorproject.socialmediaanalytics.repository.PostRepository;

@Service
public class PostService {

    private final PostRepository postRepository;

    // constructor injection
    public PostService(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    public List<Post> findAll() {
        return postRepository.findAll();
    }

    public Optional<Post> findById(Long id) {
        return postRepository.findById(id);
    }

  public Post save(Post post) {
    // Analyze and set sentiment before saving
    post.setSentiment(analyzeSentiment(post.getContent()));
    return postRepository.save(post);
}
    public void deleteById(Long id) {
        postRepository.deleteById(id);
    }

    // convenience: increment likes
    public Optional<Post> incrementLikes(Long id) {
        return postRepository.findById(id).map(post -> {
            post.setLikes((post.getLikes() == null ? 0 : post.getLikes()) + 1);
            return postRepository.save(post);
        });
    }
    private String analyzeSentiment(String content) {
        if (content == null || content.isBlank()) return "neutral";

        String lower = content.toLowerCase();

        // Simple keyword-based approach
        String[] positiveWords = {"good", "great", "amazing", "love", "happy", "awesome", "fantastic", "excellent"};
        String[] negativeWords = {"bad", "sad", "angry", "hate", "terrible", "worst", "awful", "disappointed"};

        long positiveCount = java.util.Arrays.stream(positiveWords)
            .filter(lower::contains)
            .count();

        long negativeCount = java.util.Arrays.stream(negativeWords)
            .filter(lower::contains)
            .count();

        if (positiveCount > negativeCount) return "positive";
        else if (negativeCount > positiveCount) return "negative";
        else return "neutral";
    }
}
