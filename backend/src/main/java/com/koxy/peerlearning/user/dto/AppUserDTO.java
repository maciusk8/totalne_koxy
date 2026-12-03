package com.koxy.peerlearning.user.dto;

public class AppUserDTO {
    private long id;
    private String firstName;
    private String lastName;
    private long editionId;
    private String edition;
    private Long currentSemesterId;
    private String currentSemester;

    public AppUserDTO(
            long id,
            String firstName,
            String lastName,
            long editionId,
            String edition,
            Long currentSemesterId,
            String currentSemester
    ) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.editionId = editionId;
        this.edition = edition;
        this.currentSemesterId = currentSemesterId;
        this.currentSemester = currentSemester;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public long getEditionId() {
        return editionId;
    }

    public void setEditionId(long editionId) {
        this.editionId = editionId;
    }

    public String getEdition() {
        return edition;
    }

    public void setEdition(String edition) {
        this.edition = edition;
    }

    public Long getCurrentSemesterId() {
        return currentSemesterId;
    }

    public void setCurrentSemesterId(Long currentSemesterId) {
        this.currentSemesterId = currentSemesterId;
    }

    public String getCurrentSemester() {
        return currentSemester;
    }

    public void setCurrentSemester(String currentSemester) {
        this.currentSemester = currentSemester;
    }
}
