package com.koxy.peerlearning.post.answer;

import com.koxy.peerlearning.api.generated.model.AnswerDto;
import com.koxy.peerlearning.post.answer.vote.VoteCounts;
import org.springframework.stereotype.Component;

@Component
public class AnswerMapper {

    public AnswerDto toDTO(Answer answer) {
        return toDTO(answer, VoteCounts.ZERO);
    }

    public AnswerDto toDTO(Answer answer, VoteCounts counts) {
        return new AnswerDto(
                answer.getId(),
                answer.getUser().getId(),
                answer.getContent(),
                answer.getCreationDate(),
                answer.getUpdateDate(),
                counts.getLikes(),
                counts.getDislikes()
        );
    }
}
