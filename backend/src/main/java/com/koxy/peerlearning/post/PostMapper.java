package com.koxy.peerlearning.post;

import com.koxy.peerlearning.api.generated.model.PostDetailsDto;
import com.koxy.peerlearning.api.generated.model.PostDto;
import com.koxy.peerlearning.post.answer.Answer;
import com.koxy.peerlearning.post.answer.AnswerMapper;
import com.koxy.peerlearning.post.answer.vote.VoteCounts;
import com.koxy.peerlearning.post.answer.vote.VoteService;
import com.koxy.peerlearning.qualifier.QualifierMapper;
import com.koxy.peerlearning.user.AppUserMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class PostMapper {

    private final AppUserMapper appUserMapper;
    private final QualifierMapper qualifierMapper;
    private final AnswerMapper answerMapper;
    private final VoteService voteService;

    public PostMapper(
            AppUserMapper appUserMapper,
            QualifierMapper qualifierMapper,
            AnswerMapper answerMapper,
            VoteService voteService
    ) {
        this.appUserMapper = appUserMapper;
        this.qualifierMapper = qualifierMapper;
        this.answerMapper = answerMapper;
        this.voteService = voteService;
    }

    public PostDto toDTO(Post post) {
        return new PostDto(
                post.getId(),
                appUserMapper.toDTO(post.getUser()),
                post.getTitle(),
                post.getBody(),
                post.getCreationDate(),
                post.getUpdateDate(),
                post.getAnswerCount(),
                post.getQualifiers().stream().map(qualifierMapper::toDTO).toList()
        );
    }

    public PostDetailsDto toDetailsDTO(Post post) {
        List<Answer> answers = post.getAnswers();
        List<Long> answerIds = answers.stream().map(Answer::getId).toList();
        Map<Long, VoteCounts> voteCountsByAnswerId = voteService.getCountsForAnswers(answerIds);

        return new PostDetailsDto(
                toDTO(post),
                answers.stream()
                        .map(answer -> answerMapper.toDTO(
                                answer,
                                voteCountsByAnswerId.getOrDefault(answer.getId(), VoteCounts.ZERO)
                        ))
                        .toList()
        );
    }
}
