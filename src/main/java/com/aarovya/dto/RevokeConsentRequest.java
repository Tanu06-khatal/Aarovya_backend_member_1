package com.aarovya.dto;

import jakarta.validation.constraints.*;

public class RevokeConsentRequest {

    @NotBlank(message = "Revocation reason is required")
    @Size(max = 300)
    private String reason;

    public RevokeConsentRequest() {
    }

    public RevokeConsentRequest(String reason) {
        this.reason = reason;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}