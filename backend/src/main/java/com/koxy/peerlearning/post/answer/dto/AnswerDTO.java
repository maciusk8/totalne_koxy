package com.koxy.peerlearning.post.answer.dto;

import java.time.OffsetDateTime;

public record AnswerDTO(
        long id,
        long userId,
        String data,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
