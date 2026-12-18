
package com.aarovya.entity;

import java.time.Instant;

import com.aarovya.enums.FactorType;
import com.aarovya.enums.FactorStatus;

import jakarta.persistence.*;

@Entity
@Table(name = "\"authFactors\"")
public class AuthFactor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "factor_id")
    private Long factorId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "factor_type", nullable = false, length = 30)
    private FactorType factorType;

    @Column(name = "secret_encrypted", columnDefinition = "text")
    private String secretEncrypted;

    @Column(name = "challenge_hash", columnDefinition = "text")
    private String challengeHash;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "verified_at")
    private Instant verifiedAt;

    @Column(name = "attempt_count", nullable = false)
    private int attemptCount = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private FactorStatus status = FactorStatus.PENDING;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public AuthFactor() {
    }

    public AuthFactor(Long userId, FactorType factorType,
                      String challengeHash, Instant expiresAt) {

        this.userId = userId;
        this.factorType = factorType;
        this.challengeHash = challengeHash;
        this.expiresAt = expiresAt;
    }

    @PrePersist
    public void beforeInsert() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public Long getFactorId() {
        return factorId;
    }

    public void setFactorId(Long factorId) {
        this.factorId = factorId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public FactorType getFactorType() {
        return factorType;
    }

    public void setFactorType(FactorType factorType) {
        this.factorType = factorType;
    }

    public String getSecretEncrypted() {
        return secretEncrypted;
    }

    public void setSecretEncrypted(String secretEncrypted) {
        this.secretEncrypted = secretEncrypted;
    }

    public String getChallengeHash() {
        return challengeHash;
    }

    public void setChallengeHash(String challengeHash) {
        this.challengeHash = challengeHash;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public Instant getVerifiedAt() {
        return verifiedAt;
    }

    public void setVerifiedAt(Instant verifiedAt) {
        this.verifiedAt = verifiedAt;
    }

    public int getAttemptCount() {
        return attemptCount;
    }

    public void setAttemptCount(int attemptCount) {
        this.attemptCount = attemptCount;
    }

    public FactorStatus getStatus() {
        return status;
    }

    public void setStatus(FactorStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
