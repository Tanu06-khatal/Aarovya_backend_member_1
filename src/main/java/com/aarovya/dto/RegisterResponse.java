package com.aarovya.dto;

public class RegisterResponse {

    private Long userId;
    private Long patientId;
    private String fullName;
    private String email;
    private String role;
    private boolean emailVerified;
    private String message;

    public RegisterResponse() {
    }

    public RegisterResponse(
            Long userId,
            Long patientId,
            String fullName,
            String email,
            String role,
            boolean emailVerified,
            String message) {

        this.userId = userId;
        this.patientId = patientId;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.emailVerified = emailVerified;
        this.message = message;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isEmailVerified() {
        return emailVerified;
    }

    public void setEmailVerified(boolean emailVerified) {
        this.emailVerified = emailVerified;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}