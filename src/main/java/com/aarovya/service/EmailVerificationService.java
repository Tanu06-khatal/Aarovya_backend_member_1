package com.aarovya.service;

import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.aarovya.dto.MessageResponse;

import com.aarovya.entity.AuthFactor;
import com.aarovya.entity.User;

import com.aarovya.enums.FactorType;
import com.aarovya.enums.FactorStatus;
import com.aarovya.enums.UserStatus;

import com.aarovya.exception.BadRequestException;
import com.aarovya.exception.ConflictException;

import com.aarovya.repository.AuthFactorRepository;
import com.aarovya.repository.UserRepository;

import com.aarovya.security.TokenService;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.LockModeType;

@Service
public class EmailVerificationService {

    private static final Logger logger =
            LoggerFactory.getLogger(
                    EmailVerificationService.class);

    private final AuthFactorRepository authFactorRepository;

    private final UserRepository userRepository;

    private final TokenService tokenService;

    private final EmailService emailService;

    private final AuditLogService auditLogService;

    private final long verificationExpiration;

    @PersistenceContext
    private EntityManager entityManager;

    public EmailVerificationService(
            AuthFactorRepository authFactorRepository,
            UserRepository userRepository,
            TokenService tokenService,
            EmailService emailService,
            AuditLogService auditLogService,
            @Value("${app.auth.email-verification-expiration}")
            long verificationExpiration) {

        this.authFactorRepository = authFactorRepository;
        this.userRepository = userRepository;
        this.tokenService = tokenService;
        this.emailService = emailService;
        this.auditLogService = auditLogService;
        this.verificationExpiration = verificationExpiration;
    }

    // Generate email verification challenge

    @Transactional
    public void createVerificationChallenge(User user) {

        if (user.isEmailVerified()) {

            throw new ConflictException(
                    "Email is already verified");
        }

        Instant now = Instant.now();

        // Revoke previous pending verification challenges

        List<AuthFactor> previousFactors =
                authFactorRepository
                    .findByUserIdAndFactorTypeAndStatus(
                        user.getUserId(),
                        FactorType.EMAIL_VERIFICATION,
                        FactorStatus.PENDING);

        for (AuthFactor factor : previousFactors) {

            factor.setStatus(FactorStatus.REVOKED);
        }

        authFactorRepository.saveAll(previousFactors);

        // Generate secure random token

        String token =
                tokenService.generateRefreshToken();

        String tokenHash =
                tokenService.hashToken(token);

        // Create verification factor

        AuthFactor factor = new AuthFactor();

        factor.setUserId(user.getUserId());

        factor.setFactorType(
                FactorType.EMAIL_VERIFICATION);

        factor.setChallengeHash(tokenHash);

        factor.setStatus(FactorStatus.PENDING);

        factor.setAttemptCount(0);

        factor.setCreatedAt(now);

        factor.setExpiresAt(
                now.plusMillis(verificationExpiration));

        authFactorRepository.save(factor);

        String email = user.getEmail();

        // Send email only after database commit

        TransactionSynchronizationManager
            .registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCommit() {

                        try {

                            emailService.sendVerificationEmail(
                                    email, token);

                        } catch (RuntimeException ex) {

                            logger.warn(
                                "Verification email delivery failed. "
                                + "User ID: {}",
                                user.getUserId());
                        }
                    }
                });
    }

    // Verify email using submitted token

    @Transactional
    public MessageResponse verifyEmail(String token) {

        if (token == null
                || !token.matches("^[A-Za-z0-9_-]{43}$")) {

            throw new BadRequestException(
                    "Invalid or expired verification token");
        }

        String tokenHash =
                tokenService.hashToken(token);

        AuthFactor existingFactor =
                authFactorRepository
                    .findByChallengeHashAndFactorType(
                        tokenHash,
                        FactorType.EMAIL_VERIFICATION)
                    .orElseThrow(() ->
                        new BadRequestException(
                            "Invalid or expired verification token"));

        AuthFactor factor =
                authFactorRepository
                    .findLockedByFactorId(
                            existingFactor.getFactorId())
                    .orElseThrow(() ->
                        new BadRequestException(
                            "Invalid or expired verification token"));

        // Refresh the entity while holding the lock

        entityManager.refresh(
                factor,
                LockModeType.PESSIMISTIC_WRITE);

        Instant now = Instant.now();

        if (!tokenHash.equals(factor.getChallengeHash())
                || factor.getStatus() != FactorStatus.PENDING
                || factor.getExpiresAt() == null
                || !factor.getExpiresAt().isAfter(now)) {

            throw new BadRequestException(
                    "Invalid or expired verification token");
        }

        User user = userRepository
                .findById(factor.getUserId())
                .orElseThrow(() ->
                    new BadRequestException(
                        "Invalid verification request"));

        if (user.getStatus() != UserStatus.ACTIVE) {

            throw new BadRequestException(
                    "Account is unavailable");
        }

        // Mark user email as verified

        user.setEmailVerified(true);

        user.setUpdatedAt(now);

        userRepository.save(user);

        // Mark token as used

        factor.setStatus(FactorStatus.VERIFIED);

        factor.setVerifiedAt(now);

        authFactorRepository.save(factor);

        // Record successful verification

        auditLogService.logSuccess(
                user.getUserId(),
                null,
                "USER",
                user.getUserId(),
                "EMAIL_VERIFICATION",
                "Email verified successfully",
                null,
                null);

        return new MessageResponse(
                "Email verified successfully");
    }
}