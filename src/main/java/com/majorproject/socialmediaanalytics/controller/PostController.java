package com.majorproject.socialmediaanalytics.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.majorproject.socialmediaanalytics.model.Post;
import com.majorproject.socialmediaanalytics.service.PostService;

@RestController
@RequestMapping("/posts")
@CrossOrigin(origins = "*") // simple dev CORS; tighten later for production
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    // --- CREATE ---
    @PostMapping("/add")
    public ResponseEntity<Post> createPost(@RequestBody Post post) {
        Post saved = postService.save(post); // Sentiment is added here
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // --- READ ALL ---
    @GetMapping
    public ResponseEntity<List<Post>> getAllPosts() {
        return ResponseEntity.ok(postService.findAll());
    }

    // --- READ BY ID ---
    @GetMapping("/{id}")
    public ResponseEntity<Post> getPostById(@PathVariable Long id) {
        Optional<Post> post = postService.findById(id);
        return post.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // --- UPDATE ENTIRE POST ---
    @PutMapping("/{id}")
    public ResponseEntity<Post> updatePost(@PathVariable Long id, @RequestBody Post incoming) {
        Optional<Post> existing = postService.findById(id);
        if (existing.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Post post = existing.get();
        post.setUsername(incoming.getUsername());
        post.setContent(incoming.getContent());
        post.setPlatform(incoming.getPlatform());
        post.setLikes(incoming.getLikes());
        post.setShares(incoming.getShares());

        Post saved = postService.save(post); // also updates sentiment
        return ResponseEntity.ok(saved);
    }

    // --- PARTIAL UPDATE (PATCH) ---
    @PatchMapping("/{id}")
    public ResponseEntity<Post> patchPost(@PathVariable Long id, @RequestBody Post incoming) {
        Optional<Post> existing = postService.findById(id);
        if (existing.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Post post = existing.get();
        if (incoming.getUsername() != null) post.setUsername(incoming.getUsername());
        if (incoming.getContent() != null) post.setContent(incoming.getContent());
        if (incoming.getPlatform() != null) post.setPlatform(incoming.getPlatform());
        if (incoming.getLikes() != null) post.setLikes(incoming.getLikes());
        if (incoming.getShares() != null) post.setShares(incoming.getShares());

        Post saved = postService.save(post); // also updates sentiment
        return ResponseEntity.ok(saved);
    }

    // --- DELETE ---
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(@PathVariable Long id) {
        Optional<Post> existing = postService.findById(id);
        if (existing.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        postService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // --- INCREMENT LIKES ---
    @PatchMapping("/{id}/like")
    public ResponseEntity<Post> incrementLikes(@PathVariable Long id) {
        Optional<Post> existing = postService.findById(id);
        if (existing.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Post post = existing.get();
        post.setLikes((post.getLikes() == null ? 0 : post.getLikes()) + 1);
        Post saved = postService.save(post); // sentiment logic stays intact
        return ResponseEntity.ok(saved);
    }
}
