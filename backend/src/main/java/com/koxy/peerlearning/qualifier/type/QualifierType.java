package com.koxy.peerlearning.qualifier.type;

import com.koxy.peerlearning.qualifier.Qualifier;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
public class QualifierType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false, unique = true)
    private String name;

    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL, mappedBy = "type")
    private final List<Qualifier> qualifiers = new ArrayList<>();

    public QualifierType() {}

    public QualifierType(String name) {
        this.name = name;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<Qualifier> getQualifiers() {
        return qualifiers;
    }

    public void addQualifier(Qualifier qualifier) {
        this.qualifiers.add(qualifier);
    }
}
