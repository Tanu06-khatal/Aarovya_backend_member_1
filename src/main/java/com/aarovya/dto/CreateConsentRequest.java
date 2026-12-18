package com.aarovya.dto;

import java.time.Instant;
import java.util.List;

import jakarta.validation.constraints.*;

public class CreateConsentRequest {

    @NotNull(message = "Record ID is required")
    @Positive
    private Long recordId;

    @NotNull(message = "Recipient ID is required")
    @Positive
    private Long recipientId;

    @NotBlank(message = "Consent purpose is required")
    @Size(max = 300)
    private String purpose;

    @NotEmpty(message = "Permissions are required")
    @Size(max = 10)
    private List<@NotBlank @Size(max = 50) String> permissions;

    @NotNull(message = "Expiration time is required")
    @Future(message = "Expiration time must be in the future")
    private Instant expiresAt;

    public CreateConsentRequest() {
    }

    public CreateConsentRequest(
            Long recordId, Long recipientId,
            String purpose, List<String> permissions,
            Instant expiresAt) {

        this.recordId = recordId;
        this.recipientId = recipientId;
        this.purpose = purpose;
        this.permissions = permissions;
        this.expiresAt = expiresAt;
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

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }
}