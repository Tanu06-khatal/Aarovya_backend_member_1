package com.aarovya.dto;

import java.util.List;

public class LoginResponse {

    private Long userId;
    private String fullName;
    private String email;
    private List<String> roles;
    private boolean mfaRequired;
    private String challengeToken;
    private TokenResponse tokens;

    public LoginResponse() {
    }

    public LoginResponse(
            Long userId,
            String fullName,
            String email,
            List<String> roles,
            boolean mfaRequired,
            String challengeToken,
            TokenResponse tokens) {

        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.roles = roles;
        this.mfaRequired = mfaRequired;
        this.challengeToken = challengeToken;
        this.tokens = tokens;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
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

    public List<String> getRoles() {
        return roles;
    }

    public void setRoles(List<String> roles) {
        this.roles = roles;
    }

    public boolean isMfaRequired() {
        return mfaRequired;
    }

    public void setMfaRequired(boolean mfaRequired) {
        this.mfaRequired = mfaRequired;
    }

    public String getChallengeToken() {
        return challengeToken;
    }

    public void setChallengeToken(String challengeToken) {
        this.challengeToken = challengeToken;
    }

    public TokenResponse getTokens() {
        return tokens;
    }

    public void setTokens(TokenResponse tokens) {
        this.tokens = tokens;
    }
}