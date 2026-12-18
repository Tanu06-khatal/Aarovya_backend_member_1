package com.aarovya.entity;

import java.time.Instant;
import java.util.List;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.aarovya.enums.ConsentStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "consents")
public class Consent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "consent_id")
    private Long consentId;

    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    @Column(name = "record_id", nullable = false)
    private Long recordId;

    @Column(name = "recipient_id", nullable = false)
    private Long recipientId;

    @Column(name = "granted_by", nullable = false)
    private Long grantedBy;

    @Column(name = "purpose", nullable = false, length = 300)
    private String purpose;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "permissions",
            nullable = false,
            columnDefinition = "jsonb")
    private List<String> permissions;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ConsentStatus status;

    @Column(name = "granted_at", nullable = false)
    private Instant grantedAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @Column(name = "revoked_reason", columnDefinition = "text")
    private String revokedReason;

    // Default constructor

    public Consent() {
    }

    // Parameterized constructor

    public Consent(
            Long patientId,
            Long recordId,
            Long recipientId,
            Long grantedBy,
            String purpose,
            List<String> permissions,
            ConsentStatus status,
            Instant grantedAt,
            Instant expiresAt,
            Instant revokedAt,
            String revokedReason) {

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

    @PrePersist
    public void beforeSave() {

        if (grantedAt == null) {
            grantedAt = Instant.now();
        }

        if (status == null) {
            status = ConsentStatus.ACTIVE;
        }
    }

    // Getters and setters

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

    public ConsentStatus getStatus() {
        return status;
    }

    public void setStatus(ConsentStatus status) {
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