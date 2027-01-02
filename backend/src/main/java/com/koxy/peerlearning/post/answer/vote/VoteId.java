package com.koxy.peerlearning.post.answer.vote;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class VoteId implements Serializable {

    @Column(name = "user_id")
    private int userId;

    @Column(name = "answer_id")
    private long answerId;

    public VoteId() {}

    public VoteId(int userId, long answerId) {
        this.userId = userId;
        this.answerId = answerId;
    }

    public int getUserId() {
        return userId;
    }

    public long getAnswerId() {
        return answerId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof VoteId that)) return false;
        return userId == that.userId && answerId == that.answerId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, answerId);
    }
}
