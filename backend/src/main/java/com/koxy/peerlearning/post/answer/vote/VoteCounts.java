package com.koxy.peerlearning.post.answer.vote;

public record VoteCounts(long likes, long dislikes) {
    public static final VoteCounts ZERO = new VoteCounts(0L, 0L);
}
