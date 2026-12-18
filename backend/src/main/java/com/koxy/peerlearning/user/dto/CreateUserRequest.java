package com.koxy.peerlearning.user.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateUserRequest(
        @NotBlank String firstName,
        @NotBlank String lastName,
        Long editionId,
        Long currentSemesterId
) {
}
