package com.aarovya.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aarovya.dto.RegisterRequest;
import com.aarovya.dto.RegisterResponse;
import com.aarovya.dto.LoginRequest;
import com.aarovya.dto.LoginResponse;
import com.aarovya.dto.RefreshTokenRequest;
import com.aarovya.dto.TokenResponse;
import com.aarovya.dto.VerifyEmailRequest;
import com.aarovya.dto.ForgotPasswordRequest;
import com.aarovya.dto.ResetPasswordRequest;
import com.aarovya.dto.ChangePasswordRequest;
import com.aarovya.dto.MessageResponse;

import com.aarovya.service.AuthService;
import com.aarovya.service.AuthSessionService;
import com.aarovya.service.EmailVerificationService;
import com.aarovya.service.PasswordService;
import com.aarovya.service.CurrentUserService;

import com.aarovya.security.JwtService;

import com.aarovya.exception.UnauthorizedException;

import io.jsonwebtoken.Claims;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    private final AuthSessionService authSessionService;

    private final EmailVerificationService
            emailVerificationService;

    private final PasswordService passwordService;


    private final CurrentUserService currentUserService;

    private final JwtService jwtService;

    // Constructor

    public AuthController(
            AuthService authService,
            AuthSessionService authSessionService,
            EmailVerificationService emailVerificationService,
            PasswordService passwordService,
            CurrentUserService currentUserService,
            JwtService jwtService) {

        this.authService = authService;

        this.authSessionService = authSessionService;

        this.emailVerificationService =
                emailVerificationService;

        this.passwordService = passwordService;


        this.currentUserService = currentUserService;

        this.jwtService = jwtService;
    }

    // 1. Register patient

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        RegisterResponse response =
                authService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // 2. Login

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        LoginResponse response =
                authService.login(request);

        return ResponseEntity.ok()
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(response);
    }

    // 3. Refresh access token

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(
            @Valid @RequestBody RefreshTokenRequest request) {

        TokenResponse response =
                authSessionService.refreshSession(
                        request.getRefreshToken());

        return ResponseEntity.ok()
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(response);
    }

    // 4. Logout

    @PostMapping("/logout")
    public ResponseEntity<MessageResponse> logout(
            @RequestHeader(
                name = HttpHeaders.AUTHORIZATION,
                required = false)
                String authorizationHeader) {

        if (authorizationHeader == null
                || !authorizationHeader.startsWith("Bearer ")) {

            throw new UnauthorizedException(
                    "Access token is required");
        }

        String accessToken =
                authorizationHeader.substring(7);

        Claims claims =
                jwtService.parseAccessToken(accessToken);

        Long sessionId =
                jwtService.extractSessionId(claims);

        Long userId =
                currentUserService.getCurrentUserId();

        authSessionService.revokeSession(
                sessionId,
                userId);

        return ResponseEntity.ok(
                new MessageResponse(
                        "Logged out successfully"));
    }

    // 5. Verify email

    @PostMapping("/verify-email")
    public ResponseEntity<MessageResponse> verifyEmail(
            @Valid @RequestBody VerifyEmailRequest request) {

        emailVerificationService.verifyEmail(
                request.getToken());

        return ResponseEntity.ok(
                new MessageResponse(
                        "Email verified successfully"));
    }

    // 6. Forgot password

    @PostMapping("/forgot-password")
    public ResponseEntity<MessageResponse> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {

        passwordService.forgotPassword(request);

        return ResponseEntity.ok(
                new MessageResponse(
                    "If the account exists, password reset "
                    + "instructions will be sent"));
    }

    // 7. Reset password

    @PostMapping("/reset-password")
    public ResponseEntity<MessageResponse> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {

        passwordService.resetPassword(request);

        return ResponseEntity.ok(
                new MessageResponse(
                        "Password reset successfully"));
    }

    // 8. Change password

    @PostMapping("/change-password")
    public ResponseEntity<MessageResponse> changePassword(
            @Valid @RequestBody ChangePasswordRequest request) {

        passwordService.changePassword(request);

        return ResponseEntity.ok(
                new MessageResponse(
                        "Password changed successfully. "
                        + "Please log in again"));
    }

    }