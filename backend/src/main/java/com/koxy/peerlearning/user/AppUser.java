package com.koxy.peerlearning.user;

import com.koxy.peerlearning.post.Post;
import com.koxy.peerlearning.post.answer.Answer;
import com.koxy.peerlearning.qualifier.Qualifier;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;

@Entity
@EntityListeners(AuditingEntityListener.class)
@SQLDelete(sql = "UPDATE app_user SET deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "user")
    private List<Post> posts;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "user")
    private List<Answer> answers;

    @CreatedDate
    private OffsetDateTime createdAt;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "current_semester_id")
    private Qualifier currentSemester;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "edition_id")
    private Qualifier edition;

    @Column(name = "deleted_at")
    private OffsetDateTime deletedAt;


    public AppUser() {}

    public AppUser(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public AppUser(String firstName, String lastName, Qualifier edition, Qualifier currentSemester) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.edition = edition;
        this.currentSemester = currentSemester;
    }

    public String getName() {
        return firstName + " " + lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public List<Post> getPosts() {
        return posts;
    }

    public List<Answer> getAnswers() {
        return answers;
    }

    public OffsetDateTime getJoinDate() {
        return createdAt;
    }

    public int getId() {
        return id;
    }

    public Qualifier getCurrentSemester() {
        return currentSemester;
    }

    public Qualifier getEdition() {
        return edition;
    }
}
