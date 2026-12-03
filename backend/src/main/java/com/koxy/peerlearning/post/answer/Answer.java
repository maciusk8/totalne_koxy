package com.koxy.peerlearning.post.answer;

import com.koxy.peerlearning.post.Post;
import com.koxy.peerlearning.post.answer.dto.AnswerDTO;
import com.koxy.peerlearning.user.AppUser;
import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.Date;

@Entity
@EntityListeners(AuditingEntityListener.class)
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
    private String data;

    @CreatedDate
    private Date createdAt;

    @LastModifiedDate
    private Date updatedAt;

    public Answer() {}

    public Answer(AppUser user, Post post, String data) {
        this.user = user;
        this.post = post;
        this.data = data;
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

    public String getData() {
        return data;
    }

    public Date getCreationDate() {
        return createdAt;
    }

    public Date getUpdateDate() {
        return updatedAt;
    }

    public AnswerDTO toDTO() {
        return new AnswerDTO(this.id, this.post.getId(), this.user.getId(), this.data, this.createdAt, this.updatedAt);
    }
}
