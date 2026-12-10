package com.koxy.peerlearning.post.dto;

import java.util.List;

public record CreatePostRequest(String title, String body, List<String> tags) {
}
