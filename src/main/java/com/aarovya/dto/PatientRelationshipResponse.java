package com.aarovya.dto;

import java.time.Instant;

public class PatientRelationshipResponse {

    private Long relationshipId;
    private Long patientId;
    private Long guardianId;
    private String relationshipType;
    private String status;
    private Long verifiedBy;
    private Instant verifiedAt;
    private Instant createdAt;

    public PatientRelationshipResponse() {
    }

    public PatientRelationshipResponse(
            Long relationshipId, Long patientId,
            Long guardianId, String relationshipType,
            String status, Long verifiedBy,
            Instant verifiedAt, Instant createdAt) {

        this.relationshipId = relationshipId;
        this.patientId = patientId;
        this.guardianId = guardianId;
        this.relationshipType = relationshipType;
        this.status = status;
        this.verifiedBy = verifiedBy;
        this.verifiedAt = verifiedAt;
        this.createdAt = createdAt;
    }

    public Long getRelationshipId() {
        return relationshipId;
    }

    public void setRelationshipId(Long relationshipId) {
        this.relationshipId = relationshipId;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public Long getGuardianId() {
        return guardianId;
    }

    public void setGuardianId(Long guardianId) {
        this.guardianId = guardianId;
    }

    public String getRelationshipType() {
        return relationshipType;
    }

    public void setRelationshipType(String relationshipType) {
        this.relationshipType = relationshipType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getVerifiedBy() {
        return verifiedBy;
    }

    public void setVerifiedBy(Long verifiedBy) {
        this.verifiedBy = verifiedBy;
    }

    public Instant getVerifiedAt() {
        return verifiedAt;
    }

    public void setVerifiedAt(Instant verifiedAt) {
        this.verifiedAt = verifiedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}