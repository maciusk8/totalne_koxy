package com.koxy.peerlearning.post;

import com.koxy.peerlearning.post.answer.Answer;
import com.koxy.peerlearning.post.answer.AnswerService;
import com.koxy.peerlearning.post.dto.CreatePostRequest;
import com.koxy.peerlearning.qualifier.Qualifier;
import com.koxy.peerlearning.qualifier.QualifierService;
import com.koxy.peerlearning.user.AppUser;
import com.koxy.peerlearning.user.AppUserService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class PostService {
    private final PostRepository postRepository;
    private final AppUserService appUserService;
    private final QualifierService qualifierService;
    private final AnswerService answerService;

    public PostService(
            PostRepository postRepository,
            AppUserService appUserService,
            QualifierService qualifierService,
            AnswerService answerService
    ) {
        this.postRepository = postRepository;
        this.appUserService = appUserService;
        this.qualifierService = qualifierService;
        this.answerService = answerService;
    }

    public List<Post> findAll() {
        return this.postRepository.findAll();
    }

    public Optional<Post> findById(long id) {
        return this.postRepository.findById(id);
    }

    @Transactional
    public Post createPost(CreatePostRequest request) {
        if (request.title() == null || request.title().isBlank() || request.body() == null || request.body().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title and body are required");
        }
        AppUser user = this.appUserService.getUserById(request.userId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + request.userId()));
        List<Long> qIds = request.qualifierIds() == null ? List.of() : request.qualifierIds();
        List<Qualifier> qualifiers = this.qualifierService.findAllById(qIds);
        Post post = new Post(user, request.title().trim(), request.body().trim(), qualifiers);
        return this.postRepository.save(post);
    }

    @Transactional
    public Answer addAnswer(long postId, long userId, String data) {
        if (data == null || data.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Answer content is required");
        }
        Post post = this.postRepository.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found: " + postId));
        AppUser user = this.appUserService.getUserById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + userId));
        Answer answer = this.answerService.save(new Answer(user, post, data.trim()));
        post.incrementAnswerCount();
        this.postRepository.save(post);
        return answer;
    }
}
