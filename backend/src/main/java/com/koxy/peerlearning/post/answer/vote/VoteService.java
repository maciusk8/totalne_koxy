package com.koxy.peerlearning.post.answer.vote;

import com.koxy.peerlearning.api.generated.model.VoteSummaryDto;
import com.koxy.peerlearning.post.answer.Answer;
import com.koxy.peerlearning.post.answer.AnswerRepository;
import com.koxy.peerlearning.user.AppUser;
import com.koxy.peerlearning.user.AppUserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class VoteService {

    private final VoteRepository voteRepository;
    private final AnswerRepository answerRepository;
    private final AppUserRepository appUserRepository;

    public VoteService(
            VoteRepository voteRepository,
            AnswerRepository answerRepository,
            AppUserRepository appUserRepository
    ) {
        this.voteRepository = voteRepository;
        this.answerRepository = answerRepository;
        this.appUserRepository = appUserRepository;
    }

    @Transactional
    public VoteSummaryDto vote(long answerId, int userId, int value) {
        if (value != 1 && value != -1) {
            throw new IllegalArgumentException("Vote value must be 1 or -1");
        }

        Answer answer = answerRepository.findById(answerId)
                .orElseThrow(() -> new EntityNotFoundException("Answer " + answerId + " not found"));

        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User " + userId + " not found"));

        VoteId voteId = new VoteId(userId, answerId);
        voteRepository.findById(voteId).ifPresentOrElse(
                existing -> {
                    if (existing.getValue() != (short) value) {
                        existing.setValue((short) value);
                        voteRepository.save(existing);
                    }
                },
                () -> voteRepository.save(new Vote(user, answer, (short) value))
        );

        VoteCounts counts = voteRepository.countVotesByAnswerId(answerId);
        return new VoteSummaryDto(answerId, counts.likes(), counts.dislikes(), value);
    }

    @Transactional
    public VoteSummaryDto removeVote(long answerId, int userId) {
        if (!answerRepository.existsById(answerId)) {
            throw new EntityNotFoundException("Answer " + answerId + " not found");
        }
        if (!appUserRepository.existsById(userId)) {
            throw new EntityNotFoundException("User " + userId + " not found");
        }

        VoteId voteId = new VoteId(userId, answerId);
        voteRepository.findById(voteId).ifPresent(voteRepository::delete);

        VoteCounts counts = voteRepository.countVotesByAnswerId(answerId);
        return new VoteSummaryDto(answerId, counts.likes(), counts.dislikes(), null);
    }

    @Transactional(readOnly = true)
    public VoteCounts getCountsForAnswer(long answerId) {
        return voteRepository.countVotesByAnswerId(answerId);
    }

    @Transactional(readOnly = true)
    public Map<Long, VoteCounts> getCountsForAnswers(Collection<Long> answerIds) {
        if (answerIds.isEmpty()) {
            return Map.of();
        }
        return voteRepository.countVotesByAnswerIds(answerIds).stream()
                .collect(Collectors.toMap(
                        AnswerVoteCounts::answerId,
                        row -> new VoteCounts(row.likes(), row.dislikes())
                ));
    }
}
