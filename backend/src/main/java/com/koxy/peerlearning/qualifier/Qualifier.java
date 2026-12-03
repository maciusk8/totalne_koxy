package com.koxy.peerlearning.qualifier;

import com.koxy.peerlearning.post.Post;
import com.koxy.peerlearning.qualifier.dto.QualifierDTO;
import com.koxy.peerlearning.qualifier.type.QualifierType;
import com.koxy.peerlearning.qualifier.type.dto.QualifierTypeDTO;
import com.koxy.peerlearning.user.AppUser;
import jakarta.persistence.*;

import java.util.List;

@Entity
public class Qualifier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "qualifier_type_id")
    private QualifierType type;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "currentSemester")
    private List<AppUser> usersWithThisSemester;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "edition")
    private List<AppUser> usersWithThisEditon;

    @ManyToMany(fetch = FetchType.LAZY, mappedBy = "qualifiers")
    private List<Post> postsWithThisQualifier;

    public Qualifier() {}

    public Qualifier(String name, QualifierType type) {
        this.name = name;
        this.type = type;
    }

    public QualifierDTO toDTO() {
        return new QualifierDTO(
                this.id,
                this.name,
                new QualifierTypeDTO(this.type.getId(), this.type.getName())
        );
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public QualifierType getType() {
        return type;
    }

    public List<AppUser> getUsersWithThisSemester() {
        return usersWithThisSemester;
    }

    public List<AppUser> getUsersWithThisEditon() {
        return usersWithThisEditon;
    }

    public List<Post> getPostsWithThisQualifier() {
        return postsWithThisQualifier;
    }
}
