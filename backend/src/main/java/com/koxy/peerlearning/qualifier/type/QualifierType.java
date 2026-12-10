package com.koxy.peerlearning.qualifier.type;

import com.koxy.peerlearning.qualifier.Qualifier;
import com.koxy.peerlearning.qualifier.type.dto.QualifierTypeDTO;
import jakarta.persistence.*;

import java.util.List;

@Entity
public class QualifierType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false, unique = true)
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

    public QualifierTypeDTO toDTO() {
        return new QualifierTypeDTO(this.id, this.name);
    }
}
