package com.koxy.peerlearning.user.dto;

public record AppUserDTO(
        long id,
        String firstName,
        String lastName,
        Long editionId,
        String edition,
        Long currentSemesterId,
        String currentSemester
) {
}
