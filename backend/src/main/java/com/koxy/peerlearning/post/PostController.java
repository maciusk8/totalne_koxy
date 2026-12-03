package com.koxy.peerlearning.post;

import com.koxy.peerlearning.post.answer.dto.AnswerDTO;
import com.koxy.peerlearning.post.answer.dto.CreateAnswerRequest;
import com.koxy.peerlearning.post.dto.CreatePostRequest;
import com.koxy.peerlearning.post.dto.PostDTO;
import com.koxy.peerlearning.post.dto.PostWithAnswersDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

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
    public ResponseEntity<PostWithAnswersDTO> getPostById(@PathVariable long id) {
        Optional<PostWithAnswersDTO> post = this.postService.findById(id).map(Post::toDTOWithAnswers);
        return ResponseEntity.of(post);
    }

    @PostMapping
    public ResponseEntity<PostDTO> createPost(@RequestBody CreatePostRequest request) {
        Post created = this.postService.createPost(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created.toDTO());
    }

    @PostMapping("/{id}/answers")
    public ResponseEntity<AnswerDTO> createAnswer(
            @PathVariable long id,
            @RequestBody CreateAnswerRequest request
    ) {
        AnswerDTO created = this.postService.addAnswer(id, request.userId(), request.data()).toDTO();
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
