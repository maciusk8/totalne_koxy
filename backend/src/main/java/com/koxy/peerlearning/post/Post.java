package com.koxy.peerlearning.post;


import com.koxy.peerlearning.post.answer.Answer;
import com.koxy.peerlearning.qualifier.Qualifier;
import com.koxy.peerlearning.user.AppUser;
import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.ArrayList;
import java.time.OffsetDateTime;
import java.util.List;

@Entity
@EntityListeners(AuditingEntityListener.class)
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "user_id")
    private AppUser user;

    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL, mappedBy = "post")
    private List<Answer> answers = new ArrayList<>();

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition="TEXT", nullable = false)
    private String body;

    @CreatedDate
    private OffsetDateTime createdAt;

    @LastModifiedDate
    private OffsetDateTime updatedAt;

    // TODO
    @Column(nullable = false)
    private int answerCount;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "post_qualifier",
    joinColumns = @JoinColumn(name = "post_id", referencedColumnName = "id", nullable = false),
    inverseJoinColumns = @JoinColumn(name = "qualifier_id", referencedColumnName = "id", nullable = false))
    private List<Qualifier> qualifiers = new ArrayList<>();


    public Post() {}

    public Post(String title, String body, AppUser user, List<Qualifier> qualifiers) {
        this.title = title;
        this.body = body;
        this.user = user;
        this.qualifiers = qualifiers;
    }

    public AppUser getUser() {
        return user;
    }

    public String getTitle() {
        return title;
    }

    public String getBody() {
        return body;
    }

    public int getAnswerCount() {
        return answerCount;
    }

    public OffsetDateTime getCreationDate() {
        return createdAt;
    }

    public OffsetDateTime getUpdateDate() {
        return updatedAt;
    }

    public List<Qualifier> getQualifiers() {
        return qualifiers;
    }

    public List<Answer> getAnswers() {
        return answers;
    }

    public void setQualifiers(List<Qualifier> qualifiers) {
        this.qualifiers = qualifiers;
    }

    public void incrementAnswerCount() {
        this.answerCount++;
    }

    public long getId() {
        return id;
    }

    public boolean hasQualifierWithAnyId(int[] ids) {
        for (Qualifier qualifier : qualifiers) {
            for (int id : ids) {
                if (qualifier.getId() == id) {
                    return true;
                }
            }
        }
        return false;
    }
}
