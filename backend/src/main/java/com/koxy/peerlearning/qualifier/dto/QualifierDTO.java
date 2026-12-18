package com.koxy.peerlearning.qualifier.dto;

import com.koxy.peerlearning.qualifier.type.dto.QualifierTypeDTO;

public class QualifierDTO {

    private long id;
    private String name;
    private QualifierTypeDTO type;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public QualifierTypeDTO getType() {
        return type;
    }

    public void setType(QualifierTypeDTO type) {
        this.type = type;
    }

    public QualifierDTO(long id, String name, QualifierTypeDTO type) {
        this.id = id;
        this.name = name;
        this.type = type;
    }
}
