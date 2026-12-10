package com.koxy.peerlearning.post.dto;

import com.koxy.peerlearning.user.dto.AppUserDTO;

import java.util.Date;

public record PostDTO(
        long id,
        AppUserDTO user,
        String title,
        String body,
        Date createdAt,
        Date updatedAt,
        int answerCount
) {
}