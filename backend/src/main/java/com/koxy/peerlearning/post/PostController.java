package com.koxy.peerlearning.post;

import com.koxy.peerlearning.post.dto.CreatePostRequest;
import com.koxy.peerlearning.post.dto.PostDTO;
import com.koxy.peerlearning.post.dto.PostDetailsDTO;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/posts")
public class PostController {
    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping
    public List<PostDTO> getAllPosts() {
        return this.postService.findAll().stream().map(Post::toDTO).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostDetailsDTO> getPostById(@PathVariable long id) {
        return ResponseEntity.of(postService.findById(id).map(Post::toDetailsDTO));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PostDTO addPost(@RequestBody CreatePostRequest request, @RequestHeader("X-User-Id") long userId) {
        return postService.create(request, userId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePost(@PathVariable long id) {
        postService.delete(id);
    }
}
