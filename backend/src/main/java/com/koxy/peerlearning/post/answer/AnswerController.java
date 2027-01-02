package com.koxy.peerlearning.post.answer;

import com.koxy.peerlearning.api.generated.api.AnswersApi;
import com.koxy.peerlearning.api.generated.model.VoteRequest;
import com.koxy.peerlearning.api.generated.model.VoteSummaryDto;
import com.koxy.peerlearning.post.answer.vote.VoteService;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AnswerController implements AnswersApi {

    private final VoteService voteService;

    public AnswerController(VoteService voteService) {
        this.voteService = voteService;
    }

    @Override
    public VoteSummaryDto voteAnswer(Long answerId, Integer xUserId, VoteRequest body) {
        return voteService.vote(answerId, xUserId, body.value());
    }

    @Override
    public VoteSummaryDto removeAnswerVote(Long answerId, Integer xUserId) {
        return voteService.removeVote(answerId, xUserId);
    }
}
