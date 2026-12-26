package com.koxy.peerlearning.post.answer;

import com.koxy.peerlearning.api.generated.model.AnswerDto;
import org.springframework.stereotype.Component;

@Component
public class AnswerMapper {

    public AnswerDto toDTO(Answer answer) {
        return new AnswerDto(
                answer.getId(),
                answer.getUser().getId(),
                answer.getContent(),
                answer.getCreationDate(),
                answer.getUpdateDate()
        );
    }
}
