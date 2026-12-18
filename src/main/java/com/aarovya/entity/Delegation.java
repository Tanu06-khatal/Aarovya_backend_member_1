
package com.aarovya.entity;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.aarovya.enums.DelegationStatus;

import jakarta.persistence.*;

@Entity
@Table(name = "delegations")
public class Delegation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "delegation_id")
    private Long delegationId;

    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    @Column(name = "delegate_id", nullable = false)
    private Long delegateId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "permissions", nullable = false,
            columnDefinition = "jsonb")
    private List<String> permissions = new ArrayList<>();

    @Column(name = "valid_from", nullable = false)
    private Instant validFrom;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @Column(name = "created_by", nullable = false)
    private Long createdBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private DelegationStatus status = DelegationStatus.ACTIVE;

    public Delegation() {
    }

    public Delegation(Long patientId, Long delegateId,
                      List<String> permissions,
                      Instant validFrom, Instant expiresAt,
                      Long createdBy) {

        this.patientId = patientId;
        this.delegateId = delegateId;
        this.permissions = new ArrayList<>(permissions);
        this.validFrom = validFrom;
        this.expiresAt = expiresAt;
        this.createdBy = createdBy;
    }

    @PrePersist
    public void beforeInsert() {
        if (validFrom == null) {
            validFrom = Instant.now();
        }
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
        this.permissions = new ArrayList<>(permissions);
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

    public DelegationStatus getStatus() {
        return status;
    }

    public void setStatus(DelegationStatus status) {
        this.status = status;
    }
}
