package com.aarovya.dto;

import jakarta.validation.constraints.*;

public class ChangePasswordRequest {

    @NotBlank(message = "Current password is required")
    @Size(max = 72)
    private String currentPassword;

    @NotBlank(message = "New password is required")
    @Size(min = 8, max = 72,
          message = "Password must contain 8 to 72 characters")
    private String newPassword;

    public ChangePasswordRequest() {
    }

    public ChangePasswordRequest(
            String currentPassword,
            String newPassword) {

        this.currentPassword = currentPassword;
        this.newPassword = newPassword;
    }

    public String getCurrentPassword() {
        return currentPassword;
    }

    public void setCurrentPassword(String currentPassword) {
        this.currentPassword = currentPassword;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
}