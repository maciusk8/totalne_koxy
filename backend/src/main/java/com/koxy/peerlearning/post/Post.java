package com.koxy.peerlearning.post;

import com.koxy.peerlearning.post.answer.Answer;
import com.koxy.peerlearning.post.dto.PostDTO;
import com.koxy.peerlearning.post.dto.PostWithAnswersDTO;
import com.koxy.peerlearning.qualifier.Qualifier;
import com.koxy.peerlearning.user.AppUser;
import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.ArrayList;
import java.util.Date;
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
    private List<Answer> answers;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition="TEXT", nullable = false)
    private String body;

    @CreatedDate
    private Date createdAt;

    @LastModifiedDate
    private Date updatedAt;

    // TODO
    @Column(nullable = false)
    private int answerCount;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "post_qualifier",
    joinColumns = @JoinColumn(name = "post_id", referencedColumnName = "id", nullable = false),
    inverseJoinColumns = @JoinColumn(name = "qualifier_id", referencedColumnName = "id", nullable = false))
    private List<Qualifier> qualifiers;


    public Post() {}

    public Post(AppUser user, String title, String body, List<Qualifier> qualifiers) {
        this.user = user;
        this.title = title;
        this.body = body;
        this.qualifiers = new ArrayList<>(qualifiers);
        this.answers = new ArrayList<>();
        this.answerCount = 0;
    }

    public void incrementAnswerCount() {
        this.answerCount += 1;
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

    public Date getCreationDate() {
        return createdAt;
    }

    public Date getUpdateDate() {
        return updatedAt;
    }

    public List<Qualifier> getQualifiers() {
        return qualifiers;
    }

    public long getId() {
        return id;
    }

    public PostDTO toDTO() {
        return new PostDTO(
          this.id,
          this.user.toDTO(),
          this.title,
          this.body,
          this.createdAt,
          this.updatedAt,
          this.answerCount,
          this.qualifiers == null ? List.of() : this.qualifiers.stream().map(Qualifier::toDTO).toList()
        );
    }

    public PostWithAnswersDTO toDTOWithAnswers() {
        return new PostWithAnswersDTO(this.id,
                this.user.toDTO(),
                this.title,
                this.body,
                this.createdAt,
                this.updatedAt,
                this.qualifiers == null ? List.of() : this.qualifiers.stream().map(Qualifier::toDTO).toList(),
                this.answers == null ? List.of() : this.answers.stream().map(Answer::toDTO).toList()
        );
    }
}
