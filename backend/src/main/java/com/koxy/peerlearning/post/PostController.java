package com.koxy.peerlearning.post;

import com.koxy.peerlearning.post.dto.CreatePostRequest;
import com.koxy.peerlearning.post.dto.PostDTO;
import com.koxy.peerlearning.post.dto.PostDetailsDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/posts")
public class PostController {
    private final PostService postService;
    private final PostMapper postMapper;

    public PostController(PostService postService, PostMapper postMapper) {
        this.postService = postService;
        this.postMapper = postMapper;
    }

    @GetMapping
    public List<PostDTO> getAllPosts(
            @RequestParam(value = "subject", required = false) int[] subjectQids,
            @RequestParam(value = "lecturer", required = false) int[] lecturerQids,
            @RequestParam(value = "edition", required = false) int[] editionQids,
            @RequestParam(value = "sort", required = false, defaultValue = "creation_date") String sortCriteria,
            @RequestParam(value = "sortType", required = false, defaultValue = "desc") String sortType
    ) {
        PostService.SortMode sortMode = switch (sortCriteria) {
            case "answers" -> PostService.SortMode.BY_ANSWERS;
            case "creation_date" -> PostService.SortMode.BY_CREATION_DATE;
            case "update_date" -> PostService.SortMode.BY_UPDATE_DATE;
            default -> throw new IllegalStateException("Unexpected value: " + sortCriteria);
        };

        boolean ascending = switch (sortType) {
            case "desc" -> false;
            case "asc" -> true;
            default -> throw new IllegalStateException("Unexpected value: " + sortType);
        };
        List<Post> result;
        if (subjectQids == null && lecturerQids == null && editionQids == null) {
            result = this.postService.findAllSorted(sortMode, ascending);
        } else {
            result = this.postService.findFilteredAndSorted(subjectQids, lecturerQids, editionQids, sortMode, ascending);
        }

        return result.stream().map(postMapper::toDTO).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostDetailsDTO> getPostById(@PathVariable long id) {
        return ResponseEntity.of(postService.findById(id).map(postMapper::toDetailsDTO));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PostDTO addPost(@RequestBody CreatePostRequest request, @RequestHeader("X-User-Id") long userId) {
        return postService.create(request, userId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePost(@PathVariable long id, @RequestHeader("X-User-Id") long userId) {
        postService.delete(id, userId);
    }
}
