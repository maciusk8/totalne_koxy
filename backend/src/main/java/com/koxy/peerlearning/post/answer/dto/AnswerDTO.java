package com.koxy.peerlearning.post.answer.dto;

import java.util.Date;

public class AnswerDTO {
    private long id;
    private long postId;
    private long userId;
    private String data;
    private Date createdAt;
    private Date updatedAt;

    public AnswerDTO(long id, long postId, long userId, String data, Date createdAt, Date updatedAt) {
        this.id = id;
        this.postId = postId;
        this.userId = userId;
        this.data = data;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getPostId() {
        return postId;
    }

    public void setPostId(long postId) {
        this.postId = postId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }
}
