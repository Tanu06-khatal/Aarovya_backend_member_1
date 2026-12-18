package com.aarovya.dto;

import java.time.Instant;

public class EmergencyContactResponse {

    private Long contactId;
    private Long patientId;
    private String contactName;
    private String relationship;
    private String phoneNumber;
    private int priority;
    private Instant createdAt;

    public EmergencyContactResponse() {
    }

    public EmergencyContactResponse(
            Long contactId, Long patientId,
            String contactName, String relationship,
            String phoneNumber, int priority,
            Instant createdAt) {

        this.contactId = contactId;
        this.patientId = patientId;
        this.contactName = contactName;
        this.relationship = relationship;
        this.phoneNumber = phoneNumber;
        this.priority = priority;
        this.createdAt = createdAt;
    }

    public Long getContactId() {
        return contactId;
    }

    public void setContactId(Long contactId) {
        this.contactId = contactId;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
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

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}