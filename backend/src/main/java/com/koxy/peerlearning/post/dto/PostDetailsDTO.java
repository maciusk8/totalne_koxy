package com.koxy.peerlearning.post.dto;

import com.koxy.peerlearning.post.answer.dto.AnswerDTO;

import java.util.List;

public record PostDetailsDTO(PostDTO post, List<AnswerDTO> answers) {
}