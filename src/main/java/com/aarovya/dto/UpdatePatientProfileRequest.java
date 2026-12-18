package com.aarovya.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.*;

public class UpdatePatientProfileRequest {

    @Size(min = 2, max = 150)
    @Pattern(regexp = ".*\\S.*",
             message = "Full name cannot be blank")
    private String fullName;

    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    @Size(max = 30)
    private String gender;

    @Pattern(
        regexp = "^(A|B|AB|O)[+-]$",
        message = "Invalid blood group"
    )
    private String bloodGroup;

    @Size(max = 1000)
    private String address;

    @Pattern(
        regexp = "^(en|hi|mr)$",
        message = "Unsupported language"
    )
    private String preferredLanguage;

    @NotNull(message = "Profile version is required")
    @PositiveOrZero
    private Integer version;

    public UpdatePatientProfileRequest() {
    }

    public UpdatePatientProfileRequest(
            String fullName, LocalDate dateOfBirth,
            String gender, String bloodGroup,
            String address, String preferredLanguage,
            Integer version) {

        this.fullName = fullName;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.bloodGroup = bloodGroup;
        this.address = address;
        this.preferredLanguage = preferredLanguage;
        this.version = version;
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

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPreferredLanguage() {
        return preferredLanguage;
    }

    public void setPreferredLanguage(String preferredLanguage) {
        this.preferredLanguage = preferredLanguage;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }
}