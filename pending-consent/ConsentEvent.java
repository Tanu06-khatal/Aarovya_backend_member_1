package com.aarovya.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "\"consentEvents\"")
public class ConsentEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "consent_event_id")
    private Long consentEventId;

    @Column(name = "consent_id", nullable = false)
    private Long consentId;

    @Column(name = "actor_id", nullable = false)
    private Long actorId;

    @Column(name = "action", nullable = false, length = 30)
    private String action;

    @Column(name = "reason", columnDefinition = "text")
    private String reason;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    // Default constructor

    public ConsentEvent() {
    }

    // Parameterized constructor

    public ConsentEvent(
            Long consentId,
            Long actorId,
            String action,
            String reason,
            Instant createdAt) {

        this.consentId = consentId;
        this.actorId = actorId;
        this.action = action;
        this.reason = reason;
        this.createdAt = createdAt;
    }

    @PrePersist
    public void beforeSave() {

        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    // Getters and setters

    public Long getConsentEventId() {
        return consentEventId;
    }

    public void setConsentEventId(Long consentEventId) {
        this.consentEventId = consentEventId;
    }

    public Long getConsentId() {
        return consentId;
    }

    public void setConsentId(Long consentId) {
        this.consentId = consentId;
    }

    public Long getActorId() {
        return actorId;
    }

    public void setActorId(Long actorId) {
        this.actorId = actorId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}