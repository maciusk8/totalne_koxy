package com.koxy.peerlearning.post.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record CreatePostRequest(
        String title,
        String body,
        List<Long> qualifierIds
) {
}
