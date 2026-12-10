package com.koxy.peerlearning.post.answer.dto;

import java.util.Date;

public record AnswerDTO(
        long id,
        long userId,
        String data,
        Date createdAt,
        Date updatedAt
) {
}
