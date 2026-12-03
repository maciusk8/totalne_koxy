package com.koxy.peerlearning.qualifier;

import com.koxy.peerlearning.post.Post;
import com.koxy.peerlearning.qualifier.type.QualifierType;
import com.koxy.peerlearning.user.AppUser;
import jakarta.persistence.*;

import java.util.List;

@Entity
public class Qualifier {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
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
