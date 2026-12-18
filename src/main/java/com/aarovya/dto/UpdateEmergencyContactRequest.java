package com.aarovya.dto;

import jakarta.validation.constraints.*;

public class UpdateEmergencyContactRequest {

    @Size(min = 1, max = 150)
    @Pattern(regexp = ".*\\S.*")
    private String contactName;

    @Size(min = 1, max = 50)
    @Pattern(regexp = ".*\\S.*")
    private String relationship;

    @Pattern(
        regexp = "^\\+?[0-9]{10,15}$",
        message = "Invalid phone number"
    )
    private String phoneNumber;

    @Positive
    private Integer priority;

    public UpdateEmergencyContactRequest() {
    }

    public UpdateEmergencyContactRequest(
            String contactName, String relationship,
            String phoneNumber, Integer priority) {

        this.contactName = contactName;
        this.relationship = relationship;
        this.phoneNumber = phoneNumber;
        this.priority = priority;
    }

    public String getContactName() {
        return contactName;
    }

    public void setContactName(String contactName) {
        this.contactName = contactName;
    }

    public String getRelationship() {
        return relationship;
    }

    public void setRelationship(String relationship) {
        this.relationship = relationship;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }
}