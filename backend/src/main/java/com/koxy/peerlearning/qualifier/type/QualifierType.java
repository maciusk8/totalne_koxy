package com.koxy.peerlearning.qualifier.type;

import com.koxy.peerlearning.qualifier.Qualifier;
import jakarta.persistence.*;

import java.util.List;

@Entity
public class QualifierType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false)
    private String name;

    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL, mappedBy = "type")
    private List<Qualifier> qualifiers;

    public QualifierType() {}

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<Qualifier> getQualifiers() {
        return qualifiers;
    }
}
