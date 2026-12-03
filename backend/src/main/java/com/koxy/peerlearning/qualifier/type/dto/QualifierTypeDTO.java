package com.koxy.peerlearning.qualifier.type.dto;

public class QualifierTypeDTO {
    private long id;
    private String name;

    public QualifierTypeDTO(long id, String name) {
        this.id = id;
        this.name = name;
    }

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
}
