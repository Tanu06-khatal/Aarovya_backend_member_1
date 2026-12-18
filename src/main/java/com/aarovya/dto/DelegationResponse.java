package com.aarovya.dto;

import java.time.Instant;
import java.util.List;

public class DelegationResponse {

    private Long delegationId;
    private Long patientId;
    private Long delegateId;
    private List<String> permissions;
    private Instant validFrom;
    private Instant expiresAt;
    private Instant revokedAt;
    private Long createdBy;
    private String status;

    public DelegationResponse() {
    }

    public DelegationResponse(
            Long delegationId, Long patientId,
            Long delegateId, List<String> permissions,
            Instant validFrom, Instant expiresAt,
            Instant revokedAt, Long createdBy,
            String status) {

        this.delegationId = delegationId;
        this.patientId = patientId;
        this.delegateId = delegateId;
        this.permissions = permissions;
        this.validFrom = validFrom;
        this.expiresAt = expiresAt;
        this.revokedAt = revokedAt;
        this.createdBy = createdBy;
        this.status = status;
    }

    public Long getDelegationId() {
        return delegationId;
    }

    public void setDelegationId(Long delegationId) {
        this.delegationId = delegationId;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public Long getDelegateId() {
        return delegateId;
    }

    public void setDelegateId(Long delegateId) {
        this.delegateId = delegateId;
    }

    public List<String> getPermissions() {
        return permissions;
    }

    public void setPermissions(List<String> permissions) {
        this.permissions = permissions;
    }

    public Instant getValidFrom() {
        return validFrom;
    }

    public void setValidFrom(Instant validFrom) {
        this.validFrom = validFrom;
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

    public Long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}