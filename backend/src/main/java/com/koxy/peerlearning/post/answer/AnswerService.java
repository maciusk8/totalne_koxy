package com.koxy.peerlearning.post.answer;

import com.koxy.peerlearning.api.generated.model.AnswerDto;
import com.koxy.peerlearning.api.generated.model.CreateAnswerRequest;
import com.koxy.peerlearning.post.Post;
import com.koxy.peerlearning.post.PostRepository;
import com.koxy.peerlearning.user.AppUser;
import com.koxy.peerlearning.user.AppUserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnswerService {
    private final AnswerRepository answerRepository;
    private final PostRepository postRepository;
    private final AppUserRepository appUserRepository;
    private final AnswerMapper answerMapper;

    public AnswerService(
            AnswerRepository answerRepository,
            PostRepository postRepository,
            AppUserRepository appUserRepository,
            AnswerMapper answerMapper
    ) {
        this.answerRepository = answerRepository;
        this.postRepository = postRepository;
        this.appUserRepository = appUserRepository;
        this.answerMapper = answerMapper;
    }

    @Transactional
    public AnswerDto save(long postId, CreateAnswerRequest rq) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new EntityNotFoundException("Post not found"));

        AppUser user = appUserRepository.findById(rq.userId())
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        post.incrementAnswerCount();
        Answer saved = answerRepository.save(new Answer(user, post, rq.data()));

        return answerMapper.toDTO(saved);
    }
}


