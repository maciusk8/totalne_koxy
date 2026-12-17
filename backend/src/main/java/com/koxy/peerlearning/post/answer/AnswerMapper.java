package com.koxy.peerlearning.post.answer;

import com.koxy.peerlearning.post.answer.dto.AnswerDTO;
import org.springframework.stereotype.Component;

@Component
public class AnswerMapper {

    public AnswerDTO toDTO(Answer answer) {
        return new AnswerDTO(
                answer.getId(),
                answer.getUser().getId(),
                answer.getContent(),
                answer.getCreationDate(),
                answer.getUpdateDate()
        );
    }
}
