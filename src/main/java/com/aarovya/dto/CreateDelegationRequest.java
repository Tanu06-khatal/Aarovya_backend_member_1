package com.aarovya.dto;

import java.time.Instant;
import java.util.List;

import jakarta.validation.constraints.*;

public class CreateDelegationRequest {

    @NotNull(message = "Delegate ID is required")
    @Positive
    private Long delegateId;

    @NotEmpty(message = "Permissions are required")
    @Size(max = 10)
    private List<@NotBlank @Size(max = 50) String> permissions;

    private Instant validFrom;

    @NotNull(message = "Expiration time is required")
    @Future(message = "Expiration time must be in the future")
    private Instant expiresAt;

    public CreateDelegationRequest() {
    }

    public CreateDelegationRequest(
            Long delegateId, List<String> permissions,
            Instant validFrom, Instant expiresAt) {

        this.delegateId = delegateId;
        this.permissions = permissions;
        this.validFrom = validFrom;
        this.expiresAt = expiresAt;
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
}