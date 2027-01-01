package com.koxy.peerlearning.post.answer.vote;

public interface VoteCounts {
    VoteCounts ZERO = of(0L, 0L);

    long getLikes();

    long getDislikes();

    static VoteCounts of(long likes, long dislikes) {
        return new VoteCounts() {
            @Override
            public long getLikes() {
                return likes;
            }

            @Override
            public long getDislikes() {
                return dislikes;
            }
        };
    }
}
