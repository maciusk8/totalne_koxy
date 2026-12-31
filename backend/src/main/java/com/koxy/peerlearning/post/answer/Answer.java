package com.koxy.peerlearning.post.answer;

import com.koxy.peerlearning.post.Post;
import com.koxy.peerlearning.user.AppUser;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.OffsetDateTime;

@Entity
@EntityListeners(AuditingEntityListener.class)
@SQLDelete(sql = "UPDATE answer SET deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
public class Answer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private AppUser user;

    @ManyToOne(optional = false)
    @JoinColumn(name = "post_id")
    private Post post;

    @Column(columnDefinition="TEXT", nullable = false)
    private String content;

    @CreatedDate
    private OffsetDateTime createdAt;

    @LastModifiedDate
    private OffsetDateTime updatedAt;

    @Column
    private OffsetDateTime deletedAt;

    public Answer() {}

    public Answer(AppUser user, Post post, String content) {
        this.user = user;
        this.post = post;
        this.content = content;
    }

    public long getId() {
        return id;
    }

    public AppUser getUser() {
        return user;
    }

    public Post getPost() {
        return post;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public OffsetDateTime getCreationDate() {
        return createdAt;
    }

    public OffsetDateTime getUpdateDate() {
        return updatedAt;
    }
}
