package com.koxy.peerlearning.user;

import com.koxy.peerlearning.post.Post;
import com.koxy.peerlearning.post.answer.Answer;
import com.koxy.peerlearning.qualifier.Qualifier;
import com.koxy.peerlearning.user.dto.AppUserDTO;
import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.Date;
import java.util.List;

@Entity
@EntityListeners(AuditingEntityListener.class)
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @OneToMany(cascade =  CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "user")
    private List<Post> posts;

    @OneToMany(cascade =  CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "user")
    private List<Answer> answers;

    @CreatedDate
    private Date createdAt;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "current_semester_id")
    private Qualifier currentSemester;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "edition_id")
    private Qualifier edition;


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

    public List<Post> getPosts() {
        return posts;
    }

    public List<Answer> getAnswers() {
        return answers;
    }

    public Date getJoinDate() {
        return createdAt;
    }

    public long getId() {
        return id;
    }

    public Qualifier getCurrentSemester() {
        return currentSemester;
    }

    public Qualifier getEdition() {
        return edition;
    }

    public AppUserDTO toDTO() {
        return new AppUserDTO(
                this.id,
                this.firstName,
                this.lastName,
                this.edition == null ? null : this.edition.getId(),
                this.edition == null ? null : this.edition.getName(),
                this.currentSemester == null ? null : this.currentSemester.getId(),
                this.currentSemester == null ? null : this.currentSemester.getName()
        );
    }
}
