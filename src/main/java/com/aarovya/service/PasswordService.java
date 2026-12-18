package com.aarovya.service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.aarovya.dto.ForgotPasswordRequest;
import com.aarovya.dto.ResetPasswordRequest;
import com.aarovya.dto.ChangePasswordRequest;
import com.aarovya.dto.MessageResponse;

import com.aarovya.entity.User;
import com.aarovya.entity.AuthFactor;

import com.aarovya.enums.UserStatus;
import com.aarovya.enums.FactorType;
import com.aarovya.enums.FactorStatus;
import com.aarovya.enums.AuditOutcome;

import com.aarovya.exception.BadRequestException;
import com.aarovya.exception.UnauthorizedException;

import com.aarovya.repository.UserRepository;
import com.aarovya.repository.AuthFactorRepository;

import com.aarovya.security.TokenService;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.LockModeType;

@Service
public class PasswordService {

    private static final Logger logger =
            LoggerFactory.getLogger(PasswordService.class);

    private final UserRepository userRepository;

    private final AuthFactorRepository authFactorRepository;

    private final PasswordEncoder passwordEncoder;

    private final TokenService tokenService;

    private final EmailService emailService;

    private final AuthSessionService authSessionService;

    private final CurrentUserService currentUserService;

    private final AuditLogService auditLogService;

    private final long resetExpiration;

    @PersistenceContext
    private EntityManager entityManager;

    public PasswordService(
            UserRepository userRepository,
            AuthFactorRepository authFactorRepository,
            PasswordEncoder passwordEncoder,
            TokenService tokenService,
            EmailService emailService,
            AuthSessionService authSessionService,
            CurrentUserService currentUserService,
            AuditLogService auditLogService,
            @Value("${app.auth.password-reset-expiration}")
            long resetExpiration) {

        this.userRepository = userRepository;
        this.authFactorRepository = authFactorRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.emailService = emailService;
        this.authSessionService = authSessionService;
        this.currentUserService = currentUserService;
        this.auditLogService = auditLogService;
        this.resetExpiration = resetExpiration;
    }

    // ==========================================
    // 1. FORGOT PASSWORD
    // ==========================================

    @Transactional
    public MessageResponse forgotPassword(
            ForgotPasswordRequest request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        MessageResponse response = new MessageResponse(
                "If the account is eligible, "
                + "password reset instructions will be sent");

        User existingUser = userRepository
                .findByEmailIgnoreCase(email)
                .orElse(null);

        if (existingUser == null) {

            return response;
        }

        User user = userRepository
                .findLockedByUserId(
                        existingUser.getUserId())
                .orElse(null);

        if (user == null) {

            return response;
        }

        entityManager.refresh(
                user,
                LockModeType.PESSIMISTIC_WRITE);

        if (user.getStatus() != UserStatus.ACTIVE
                || !user.isEmailVerified()) {

            return response;
        }

        // Revoke previous password reset tokens

        revokePendingResetFactors(
                user.getUserId());

        Instant now = Instant.now();

        // Generate new reset token

        String token =
                tokenService.generateRefreshToken();

        String tokenHash =
                tokenService.hashToken(token);

        // Store token hash in PostgreSQL

        AuthFactor factor = new AuthFactor();

        factor.setUserId(user.getUserId());

        factor.setFactorType(
                FactorType.PASSWORD_RESET);

        factor.setChallengeHash(tokenHash);

        factor.setStatus(FactorStatus.PENDING);

        factor.setAttemptCount(0);

        factor.setCreatedAt(now);

        factor.setExpiresAt(
                now.plusMillis(resetExpiration));

        authFactorRepository.save(factor);

        // Record audit event

        auditLogService.logSuccess(
                user.getUserId(),
                null,
                "AUTHENTICATION",
                user.getUserId(),
                "PASSWORD_RESET_REQUEST",
                "Password reset requested",
                null,
                null);

        // Send email after transaction commits

        String recipient = user.getEmail();

        Long userId = user.getUserId();

        executeAfterCommit(
                () -> emailService.sendPasswordResetEmail(
                        recipient, token),
                userId);

        return response;
    }

    // ==========================================
    // 2. RESET PASSWORD
    // ==========================================

    @Transactional
    public MessageResponse resetPassword(
            ResetPasswordRequest request) {

        validateNewPassword(
                request.getNewPassword());

        String token = request.getToken();

        if (token == null
                || !token.matches(
                        "^[A-Za-z0-9_-]{43}$")) {

            throw new BadRequestException(
                    "Invalid or expired reset token");
        }

        String tokenHash =
                tokenService.hashToken(token);

        AuthFactor existingFactor =
                authFactorRepository
                    .findByChallengeHashAndFactorType(
                        tokenHash,
                        FactorType.PASSWORD_RESET)
                    .orElseThrow(() ->
                        new BadRequestException(
                            "Invalid or expired reset token"));

        // Lock user before locking factor

        User user = userRepository
                .findLockedByUserId(
                        existingFactor.getUserId())
                .orElseThrow(() ->
                    new BadRequestException(
                        "Invalid reset request"));

        entityManager.refresh(
                user,
                LockModeType.PESSIMISTIC_WRITE);

        AuthFactor factor =
                authFactorRepository
                    .findLockedByFactorId(
                        existingFactor.getFactorId())
                    .orElseThrow(() ->
                        new BadRequestException(
                            "Invalid or expired reset token"));

        entityManager.refresh(
                factor,
                LockModeType.PESSIMISTIC_WRITE);

        Instant now = Instant.now();

        // Validate reset token

        if (!tokenHash.equals(factor.getChallengeHash())
                || factor.getFactorType()
                        != FactorType.PASSWORD_RESET
                || factor.getStatus()
                        != FactorStatus.PENDING
                || factor.getExpiresAt() == null
                || !factor.getExpiresAt().isAfter(now)) {

            throw new BadRequestException(
                    "Invalid or expired reset token");
        }

        if (user.getStatus() != UserStatus.ACTIVE
                || !user.isEmailVerified()) {

            throw new BadRequestException(
                    "Account is unavailable");
        }

        // Prevent reuse of current password

        if (passwordEncoder.matches(
                request.getNewPassword(),
                user.getPasswordHash())) {

            throw new BadRequestException(
                    "New password must be different "
                    + "from the current password");
        }

        // Update password

        user.setPasswordHash(
                passwordEncoder.encode(
                        request.getNewPassword()));

        user.setUpdatedAt(now);

        userRepository.save(user);

        // Mark reset token as consumed

        factor.setStatus(FactorStatus.VERIFIED);

        factor.setVerifiedAt(now);

        authFactorRepository.saveAndFlush(factor);

        // Revoke remaining reset tokens

        revokePendingResetFactors(
                user.getUserId());

        // Revoke existing authenticated sessions

        authSessionService.revokeAllSessions(
                user.getUserId());

        

        // Record audit event

        auditLogService.logSuccess(
                user.getUserId(),
                null,
                "USER",
                user.getUserId(),
                "PASSWORD_RESET",
                "Password reset successfully",
                null,
                null);

        String email = user.getEmail();

        executeAfterCommit(
                () -> emailService
                        .sendPasswordChangedEmail(email),
                user.getUserId());

        return new MessageResponse(
                "Password reset successfully. "
                + "Please log in again");
    }

    // ==========================================
    // 3. CHANGE PASSWORD
    // ==========================================

    @Transactional
    public MessageResponse changePassword(
            ChangePasswordRequest request) {

        Long userId =
                currentUserService.getCurrentUserId();

        validateNewPassword(
                request.getNewPassword());

        User user = userRepository
                .findLockedByUserId(userId)
                .orElseThrow(() ->
                    new UnauthorizedException(
                        "Account is unavailable"));

        entityManager.refresh(
                user,
                LockModeType.PESSIMISTIC_WRITE);

        if (user.getStatus() != UserStatus.ACTIVE
                || !user.isEmailVerified()) {

            throw new UnauthorizedException(
                    "Account is unavailable");
        }

        String currentPassword =
                request.getCurrentPassword();

        // Validate current password

        if (currentPassword == null
                || currentPassword
                    .getBytes(StandardCharsets.UTF_8)
                    .length > 72
                || !passwordEncoder.matches(
                        currentPassword,
                        user.getPasswordHash())) {

            auditLogService.logFailure(
                    userId,
                    null,
                    "USER",
                    userId,
                    "PASSWORD_CHANGE",
                    AuditOutcome.FAILURE,
                    "Current password verification failed",
                    null,
                    null);

            throw new BadRequestException(
                    "Current password is incorrect");
        }

        // Prevent same password

        if (passwordEncoder.matches(
                request.getNewPassword(),
                user.getPasswordHash())) {

            throw new BadRequestException(
                    "New password must be different "
                    + "from the current password");
        }

        // Update password

        user.setPasswordHash(
                passwordEncoder.encode(
                        request.getNewPassword()));

        user.setUpdatedAt(Instant.now());

        userRepository.save(user);

        // Revoke pending reset tokens

        revokePendingResetFactors(userId);

        // Revoke existing sessions

        authSessionService.revokeAllSessions(userId);

        

        // Record audit event

        auditLogService.logSuccess(
                userId,
                null,
                "USER",
                userId,
                "PASSWORD_CHANGE",
                "Password changed successfully",
                null,
                null);

        String email = user.getEmail();

        executeAfterCommit(
                () -> emailService
                        .sendPasswordChangedEmail(email),
                userId);

        return new MessageResponse(
                "Password changed successfully. "
                + "Please log in again");
    }

    // ==========================================
    // 4. PASSWORD VALIDATION
    // ==========================================

    private void validateNewPassword(String password) {

        if (password == null
                || password.isBlank()
                || password.length() < 8) {

            throw new BadRequestException(
                    "Password must contain "
                    + "at least 8 characters");
        }

        int passwordBytes =
                password.getBytes(
                        StandardCharsets.UTF_8).length;

        if (passwordBytes > 72) {

            throw new BadRequestException(
                    "Password must not exceed "
                    + "72 UTF-8 bytes");
        }
    }

    // ==========================================
    // 5. REVOKE PENDING RESET TOKENS
    // ==========================================

    private void revokePendingResetFactors(
            Long userId) {

        revokePendingFactors(
                userId,
                FactorType.PASSWORD_RESET);
    }

    // ==========================================
    // 6. REVOKE PENDING MFA CHALLENGES
    // ==========================================

    

    private void revokePendingFactors(
            Long userId,
            FactorType factorType) {

        List<AuthFactor> factors =
                authFactorRepository
                    .findByUserIdAndFactorTypeAndStatus(
                        userId,
                        factorType,
                        FactorStatus.PENDING);

        for (AuthFactor factor : factors) {

            factor.setStatus(
                    FactorStatus.REVOKED);
        }

        authFactorRepository.saveAll(factors);
    }

    // ==========================================
    // 7. EMAIL DELIVERY AFTER COMMIT
    // ==========================================

    private void executeAfterCommit(
            Runnable emailTask,
            Long userId) {

        TransactionSynchronizationManager
            .registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCommit() {

                        try {

                            emailTask.run();

                        } catch (RuntimeException ex) {

                            logger.warn(
                                "Password-related email "
                                + "delivery failed. User ID: {}",
                                userId);
                        }
                    }
                });
    }
}