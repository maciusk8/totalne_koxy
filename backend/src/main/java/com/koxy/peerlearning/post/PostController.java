package com.koxy.peerlearning.post;

import com.koxy.peerlearning.post.dto.PostDTO;
import com.koxy.peerlearning.post.dto.PostWithAnswersDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/posts")
public class PostController {

    @GetMapping
    public List<PostDTO> getAllPosts() {
        return this.postService.findAll().stream().map(Post::toDTO).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostWithAnswersDTO> getPostById(@PathVariable long id) {
        Optional<PostWithAnswersDTO> post = this.postService.findById(id).map(Post::toDTOWithAnswers);
        return ResponseEntity.of(post);
    }





    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }
}
