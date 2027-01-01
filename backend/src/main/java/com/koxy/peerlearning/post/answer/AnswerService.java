package com.koxy.peerlearning.post.answer;

import com.koxy.peerlearning.api.generated.model.AnswerDto;
import com.koxy.peerlearning.api.generated.model.CreateAnswerRequest;
import com.koxy.peerlearning.api.generated.model.UpdateAnswerRequest;
import com.koxy.peerlearning.common.exception.ForbiddenActionException;
import com.koxy.peerlearning.post.Post;
import com.koxy.peerlearning.post.PostRepository;
import com.koxy.peerlearning.post.answer.vote.VoteService;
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
    private final VoteService voteService;

    public AnswerService(
            AnswerRepository answerRepository,
            PostRepository postRepository,
            AppUserRepository appUserRepository,
            AnswerMapper answerMapper,
            VoteService voteService
    ) {
        this.answerRepository = answerRepository;
        this.postRepository = postRepository;
        this.appUserRepository = appUserRepository;
        this.answerMapper = answerMapper;
        this.voteService = voteService;
    }

    @Transactional
    public AnswerDto save(long postId, CreateAnswerRequest rq) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new EntityNotFoundException("Post not found"));

        AppUser user = appUserRepository.findById(rq.userId())
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        Answer saved = answerRepository.save(new Answer(user, post, rq.data()));

        return answerMapper.toDTO(saved);
    }

    @Transactional
    public void delete(long postId, long answerId, int userId) {
        Answer answer = answerRepository.findByIdAndPostId(answerId, postId)
                .orElseThrow(() -> new EntityNotFoundException("Answer %d not found on post %d".formatted(answerId, postId)));
        if (answer.getUser().getId() != userId) {
            throw new ForbiddenActionException("User %d is not allowed to delete answer %d".formatted(userId, answerId));
        }
        answerRepository.delete(answer);
    }

    @Transactional
    public AnswerDto update(long postId, long answerId, int userId, UpdateAnswerRequest request) {
        Answer answer = answerRepository.findByIdAndPostId(answerId, postId)
                .orElseThrow(() -> new EntityNotFoundException("Answer %d not found on post %d".formatted(answerId, postId)));
        if (answer.getUser().getId() != userId) {
            throw new ForbiddenActionException("User %d is not allowed to update answer %d".formatted(userId, answerId));
        }
        answer.setContent(request.data());
        return answerMapper.toDTO(answer, voteService.getCountsForAnswer(answerId));
    }
}


