package com.aarovya.dto;

import jakarta.validation.constraints.*;

public class CreateEmergencyContactRequest {

    @NotBlank(message = "Contact name is required")
    @Size(max = 150)
    private String contactName;

    @NotBlank(message = "Relationship is required")
    @Size(max = 50)
    private String relationship;

    @NotBlank(message = "Phone number is required")
    @Pattern(
        regexp = "^\\+?[0-9]{10,15}$",
        message = "Invalid phone number"
    )
    private String phoneNumber;

    @NotNull(message = "Priority is required")
    @Positive(message = "Priority must be positive")
    private Integer priority = 1;

    public CreateEmergencyContactRequest() {
    }

    public CreateEmergencyContactRequest(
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