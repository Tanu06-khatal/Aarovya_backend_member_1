package com.aarovya.dto;

import java.time.Instant;
import java.util.List;

public class ConsentResponse {

    private Long consentId;
    private Long patientId;
    private Long recordId;
    private Long recipientId;
    private Long grantedBy;
    private String purpose;
    private List<String> permissions;
    private String status;
    private Instant grantedAt;
    private Instant expiresAt;
    private Instant revokedAt;
    private String revokedReason;

    public ConsentResponse() {
    }

    public ConsentResponse(
            Long consentId, Long patientId,
            Long recordId, Long recipientId,
            Long grantedBy, String purpose,
            List<String> permissions, String status,
            Instant grantedAt, Instant expiresAt,
            Instant revokedAt, String revokedReason) {

        this.consentId = consentId;
        this.patientId = patientId;
        this.recordId = recordId;
        this.recipientId = recipientId;
        this.grantedBy = grantedBy;
        this.purpose = purpose;
        this.permissions = permissions;
        this.status = status;
        this.grantedAt = grantedAt;
        this.expiresAt = expiresAt;
        this.revokedAt = revokedAt;
        this.revokedReason = revokedReason;
    }

    public Long getConsentId() {
        return consentId;
    }

    public void setConsentId(Long consentId) {
        this.consentId = consentId;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public Long getRecordId() {
        return recordId;
    }

    public void setRecordId(Long recordId) {
        this.recordId = recordId;
    }

    public Long getRecipientId() {
        return recipientId;
    }

    public void setRecipientId(Long recipientId) {
        this.recipientId = recipientId;
    }

    public Long getGrantedBy() {
        return grantedBy;
    }

    public void setGrantedBy(Long grantedBy) {
        this.grantedBy = grantedBy;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public List<String> getPermissions() {
        return permissions;
    }

    public void setPermissions(List<String> permissions) {
        this.permissions = permissions;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Instant getGrantedAt() {
        return grantedAt;
    }

    public void setGrantedAt(Instant grantedAt) {
        this.grantedAt = grantedAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public Instant getRevokedAt() {
        return revokedAt;
    }

    public void setRevokedAt(Instant revokedAt) {
        this.revokedAt = revokedAt;
    }

    public String getRevokedReason() {
        return revokedReason;
    }

    public void setRevokedReason(String revokedReason) {
        this.revokedReason = revokedReason;
    }
}