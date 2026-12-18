package com.aarovya.dto;

import jakarta.validation.constraints.*;

public class VerifyEmailRequest {

    @NotBlank(message = "Verification token is required")
    @Size(max = 255)
    private String token;

    public VerifyEmailRequest() {
    }

    public VerifyEmailRequest(String token) {
        this.token = token;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}