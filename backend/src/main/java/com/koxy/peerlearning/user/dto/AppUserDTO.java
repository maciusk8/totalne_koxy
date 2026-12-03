package com.koxy.peerlearning.user.dto;

public class AppUserDTO {
    private long id;
    private String firstName;
    private String lastName;
    private String edition;
    private String currentSemester;

    public AppUserDTO(long id, String firstName, String lastName, String edition, String currentSemester) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.edition = edition;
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

    public String getEdition() {
        return edition;
    }

    public void setEdition(String edition) {
        this.edition = edition;
    }

    public String getCurrentSemester() {
        return currentSemester;
    }

    public void setCurrentSemester(String currentSemester) {
        this.currentSemester = currentSemester;
    }
}
