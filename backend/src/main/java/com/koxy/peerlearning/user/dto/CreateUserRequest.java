package com.koxy.peerlearning.user.dto;

public record CreateUserRequest(String firstName, String lastName, long editionId, Long currentSemesterId) {
}
