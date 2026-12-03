package com.koxy.peerlearning.post.dto;

import java.util.List;

public record CreatePostRequest(long userId, String title, String body, List<Long> qualifierIds) {
}
