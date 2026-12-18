package com.aarovya.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.*;

public class CreateDependentRequest {

    @NotBlank(message = "Dependent name is required")
    @Size(min = 2, max = 150)
    private String fullName;

    @NotNull(message = "Date of birth is required")
    @PastOrPresent
    private LocalDate dateOfBirth;

    @Size(max = 30)
    private String gender;

    @Pattern(regexp = "^(A|B|AB|O)[+-]$")
    private String bloodGroup;

    @NotBlank(message = "Relationship type is required")
    @Size(max = 30)
    private String relationshipType;

    @NotBlank
    @Pattern(regexp = "^(en|hi|mr)$")
    private String preferredLanguage = "en";

    public CreateDependentRequest() {
    }

    public CreateDependentRequest(
            String fullName, LocalDate dateOfBirth,
            String gender, String bloodGroup,
            String relationshipType,
            String preferredLanguage) {

        this.fullName = fullName;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.bloodGroup = bloodGroup;
        this.relationshipType = relationshipType;
        this.preferredLanguage = preferredLanguage;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public String getRelationshipType() {
        return relationshipType;
    }

    public void setRelationshipType(String relationshipType) {
        this.relationshipType = relationshipType;
    }

    public String getPreferredLanguage() {
        return preferredLanguage;
    }

    public void setPreferredLanguage(String preferredLanguage) {
        this.preferredLanguage = preferredLanguage;
    }
}