package com.aarovya.dto;

import jakarta.validation.constraints.*;

public class RefreshTokenRequest {

    @NotBlank(message = "Refresh token is required")
    @Pattern(
        regexp = "^[A-Za-z0-9_-]{43}$",
        message = "Invalid refresh token format"
    )
    private String refreshToken;

    public RefreshTokenRequest() {
    }

    public RefreshTokenRequest(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}