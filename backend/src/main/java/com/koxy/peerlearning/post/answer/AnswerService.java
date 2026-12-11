package com.koxy.peerlearning.post.answer;

import com.koxy.peerlearning.post.Post;
import com.koxy.peerlearning.post.PostRepository;
import com.koxy.peerlearning.post.answer.dto.AnswerDTO;
import com.koxy.peerlearning.post.answer.dto.AnswerRq;
import com.koxy.peerlearning.user.AppUser;
import com.koxy.peerlearning.user.AppUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AnswerService {
    private final AnswerRepository answerRepository;
    private final PostRepository postRepository;
    private final AppUserRepository appUserRepository;

    public AnswerService(
            AnswerRepository answerRepository,
            PostRepository postRepository,
            AppUserRepository appUserRepository
    ) {
        this.answerRepository = answerRepository;
        this.postRepository = postRepository;
        this.appUserRepository = appUserRepository;
    }

    @Transactional
    public AnswerDTO save(long postId, AnswerRq rq) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));

        AppUser user = appUserRepository.findById(rq.userId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        post.incrementAnswerCount();
        Answer saved = answerRepository.save(new Answer(user, post, rq.data()));

        return saved.toDTO();
    }
}


