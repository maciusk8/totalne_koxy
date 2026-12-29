package com.koxy.peerlearning.post;

import com.koxy.peerlearning.api.generated.api.PostsApi;
import com.koxy.peerlearning.api.generated.model.AnswerDto;
import com.koxy.peerlearning.api.generated.model.CreateAnswerRequest;
import com.koxy.peerlearning.api.generated.model.CreatePostRequest;
import com.koxy.peerlearning.api.generated.model.PostDetailsDto;
import com.koxy.peerlearning.api.generated.model.PostDto;
import com.koxy.peerlearning.api.generated.model.SortCriteria;
import com.koxy.peerlearning.api.generated.model.SortType;
import com.koxy.peerlearning.post.answer.AnswerService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class PostController implements PostsApi {
    private final PostService postService;
    private final PostMapper postMapper;
    private final AnswerService answerService;

    public PostController(PostService postService, PostMapper postMapper, AnswerService answerService) {
        this.postService = postService;
        this.postMapper = postMapper;
        this.answerService = answerService;
    }

    @Override
    public List<PostDto> getAllPosts(
            List<Integer> subjectQids,
            List<Integer> lecturerQids,
            List<Integer> editionQids,
            SortCriteria sortCriteria,
            SortType sortType
    ) {
        SortCriteria effectiveSort = sortCriteria == null ? SortCriteria.ANSWERS : sortCriteria;
        SortType effectiveSortType = sortType == null ? SortType.DESC : sortType;

        PostService.SortMode sortMode = switch (effectiveSort) {
            case ANSWERS -> PostService.SortMode.BY_ANSWERS;
            case CREATION_DATE -> PostService.SortMode.BY_CREATION_DATE;
            case UPDATE_DATE -> PostService.SortMode.BY_UPDATE_DATE;
        };

        boolean ascending = effectiveSortType == SortType.ASC;

        int[] subjectIds = toIntArrayOrNull(subjectQids);
        int[] lecturerIds = toIntArrayOrNull(lecturerQids);
        int[] editionIds = toIntArrayOrNull(editionQids);

        List<Post> result;
        if (subjectIds == null && lecturerIds == null && editionIds == null) {
            result = this.postService.findAllSorted(sortMode, ascending);
        } else {
            result = this.postService.findFilteredAndSorted(subjectIds, lecturerIds, editionIds, sortMode, ascending);
        }

        return result.stream().map(postMapper::toDTO).toList();
    }

    @Override
    public PostDetailsDto getPostById(Long id) {
        return postService.findById(id)
                .map(postMapper::toDetailsDTO)
                .orElseThrow(() -> new EntityNotFoundException("Post " + id + " not found"));
    }

    @Override
    public PostDto addPost(Integer xUserId, CreatePostRequest body) {
        return postService.create(body, xUserId);
    }

    @Override
    public void deletePost(Long id, Integer xUserId) {
        postService.delete(id, xUserId);
    }

    @Override
    public AnswerDto answerPost(Long postId, CreateAnswerRequest body) {
        return answerService.save(postId, body);
    }

    private static int[] toIntArrayOrNull(List<Integer> values) {
        if (values == null || values.isEmpty()) {
            return null;
        }
        return values.stream().mapToInt(Integer::intValue).toArray();
    }
}
