package com.koxy.peerlearning.post.dto;

import com.koxy.peerlearning.qualifier.dto.QualifierDTO;
import com.koxy.peerlearning.user.dto.AppUserDTO;

import java.time.OffsetDateTime;
import java.util.List;

public record PostDTO(
        long id,
        AppUserDTO user,
        String title,
        String body,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        int answerCount,
        List<QualifierDTO> qualifiers
) {
}