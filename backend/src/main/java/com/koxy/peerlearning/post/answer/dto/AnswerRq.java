package com.koxy.peerlearning.post.answer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record AnswerRq(
        @Positive long userId,
        @NotBlank String data
) {
}
