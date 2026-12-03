package com.koxy.peerlearning.post.dto;

import com.koxy.peerlearning.qualifier.dto.QualifierDTO;
import com.koxy.peerlearning.user.dto.AppUserDTO;

import java.util.Date;
import java.util.List;

public class PostDTO {
    private long id;
    private AppUserDTO user;
    private String title;
    private String body;
    private Date createdAt;
    private Date updatedAt;
    private int answerCount;
    private List<QualifierDTO> qualifiers;

    public PostDTO(
            long id,
            AppUserDTO user,
            String title,
            String body,
            Date createdAt,
            Date updatedAt,
            int answerCount,
            List<QualifierDTO> qualifiers
    ) {
        this.id = id;
        this.user = user;
        this.title = title;
        this.body = body;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.answerCount = answerCount;
        this.qualifiers = qualifiers;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public AppUserDTO getUser() {
        return user;
    }

    public void setUser(AppUserDTO user) {
        this.user = user;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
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

    public int getAnswerCount() {
        return answerCount;
    }

    public void setAnswerCount(int answerCount) {
        this.answerCount = answerCount;
    }

    public List<QualifierDTO> getQualifiers() {
        return qualifiers;
    }

    public void setQualifiers(List<QualifierDTO> qualifiers) {
        this.qualifiers = qualifiers;
    }
}
