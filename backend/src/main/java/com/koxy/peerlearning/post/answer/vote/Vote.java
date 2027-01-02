package com.koxy.peerlearning.post.answer.vote;

import com.koxy.peerlearning.post.answer.Answer;
import com.koxy.peerlearning.user.AppUser;
import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.OffsetDateTime;

@Entity
@Table(name = "votes")
@EntityListeners(AuditingEntityListener.class)
public class Vote {

    @EmbeddedId
    private VoteId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("userId")
    @JoinColumn(name = "user_id")
    private AppUser user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("answerId")
    @JoinColumn(name = "answer_id")
    private Answer answer;

    @Column(nullable = false)
    private short value;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    public Vote() {}

    public Vote(AppUser user, Answer answer, short value) {
        this.id = new VoteId(user.getId(), answer.getId());
        this.user = user;
        this.answer = answer;
        this.value = value;
    }

    public VoteId getId() {
        return id;
    }

    public AppUser getUser() {
        return user;
    }

    public Answer getAnswer() {
        return answer;
    }

    public short getValue() {
        return value;
    }

    public void setValue(short value) {
        this.value = value;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
