package com.aarovya.service;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aarovya.dto.TokenResponse;

import com.aarovya.entity.AuthSession;
import com.aarovya.entity.User;

import com.aarovya.enums.UserStatus;

import com.aarovya.exception.UnauthorizedException;

import com.aarovya.repository.AuthSessionRepository;
import com.aarovya.repository.UserRepository;

import com.aarovya.security.CustomUserDetails;
import com.aarovya.security.CustomUserDetailsService;
import com.aarovya.security.JwtService;
import com.aarovya.security.TokenService;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.LockModeType;

@Service
public class AuthSessionService {

    private final AuthSessionRepository sessionRepository;
    private final UserRepository userRepository;

    private final JwtService jwtService;
    private final TokenService tokenService;
    private final CustomUserDetailsService userDetailsService;

    @PersistenceContext
    private EntityManager entityManager;

    public AuthSessionService(
            AuthSessionRepository sessionRepository,
            JwtService jwtService,
            TokenService tokenService,
            CustomUserDetailsService userDetailsService,
            UserRepository userRepository) {

        this.sessionRepository = sessionRepository;
        this.jwtService = jwtService;
        this.tokenService = tokenService;
        this.userDetailsService = userDetailsService;
        this.userRepository = userRepository;
    }

    // 1. Create session

    @Transactional
    public TokenResponse createSession(Long userId) {

        lockUser(userId);

        validateUser(userId);

        Instant now = Instant.now();

        // Generate refresh token

        String refreshToken =
                tokenService.generateRefreshToken();

        String tokenHash =
                tokenService.hashToken(refreshToken);

        // Create session record

        AuthSession session = new AuthSession();

        session.setUserId(userId);
        session.setTokenHash(tokenHash);
        session.setCreatedAt(now);

        session.setExpiresAt(
                now.plusMillis(
                        tokenService.getRefreshExpiration()));

        session.setRevokedAt(null);

        AuthSession savedSession =
                sessionRepository.saveAndFlush(session);

        // Generate JWT access token

        String accessToken =
                jwtService.generateAccessToken(
                        userId,
                        savedSession.getSessionId());

        return new TokenResponse(
                accessToken,
                refreshToken,
                jwtService.getAccessExpiration() / 1000);
    }

    // 2. Refresh session

    @Transactional
    public TokenResponse refreshSession(String refreshToken) {

        if (refreshToken == null
                || !refreshToken.matches(
                        "^[A-Za-z0-9_-]{43}$")) {

            throw new UnauthorizedException(
                    "Invalid refresh token");
        }

        String tokenHash =
                tokenService.hashToken(refreshToken);

        // Find existing session

        AuthSession existingSession = sessionRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() ->
                    new UnauthorizedException(
                            "Invalid refresh token"));

        // Lock user before locking session

        lockUser(existingSession.getUserId());

        AuthSession session = sessionRepository
                .findLockedBySessionId(
                        existingSession.getSessionId())
                .orElseThrow(() ->
                    new UnauthorizedException(
                            "Invalid session"));

        entityManager.refresh(
                session,
                LockModeType.PESSIMISTIC_WRITE);

        Instant now = Instant.now();

        // Check session validity

        if (!tokenHash.equals(session.getTokenHash())
                || session.getRevokedAt() != null
                || !session.getExpiresAt().isAfter(now)) {

            throw new UnauthorizedException(
                    "Refresh token is invalid or expired");
        }

        validateUser(session.getUserId());

        // Generate new refresh token

        String newRefreshToken =
                tokenService.generateRefreshToken();

        session.setTokenHash(
                tokenService.hashToken(newRefreshToken));

        sessionRepository.saveAndFlush(session);

        // Generate new access token

        String newAccessToken =
                jwtService.generateAccessToken(
                        session.getUserId(),
                        session.getSessionId());

        return new TokenResponse(
                newAccessToken,
                newRefreshToken,
                jwtService.getAccessExpiration() / 1000);
    }

    // 3. Revoke one session

    @Transactional
    public void revokeSession(
            Long sessionId,
            Long userId) {

        lockUser(userId);

        AuthSession session = sessionRepository
                .findLockedBySessionId(sessionId)
                .orElseThrow(() ->
                    new UnauthorizedException(
                            "Invalid session"));

        entityManager.refresh(
                session,
                LockModeType.PESSIMISTIC_WRITE);

        // Check session ownership

        if (!session.getUserId().equals(userId)) {

            throw new UnauthorizedException(
                    "Invalid session");
        }

        if (session.getRevokedAt() == null) {

            session.setRevokedAt(Instant.now());

            sessionRepository.save(session);
        }
    }

    // 4. Revoke all sessions

    @Transactional
    public void revokeAllSessions(Long userId) {

        lockUser(userId);

        List<AuthSession> sessions =
                sessionRepository
                    .findByUserIdAndRevokedAtIsNull(userId);

        Instant now = Instant.now();

        for (AuthSession session : sessions) {

            session.setRevokedAt(now);
        }

        sessionRepository.saveAll(sessions);
    }

    // 5. Check user account

    private void validateUser(Long userId) {

        CustomUserDetails user =
                userDetailsService.loadUserById(userId);

        if (!user.isEnabled()
                || !user.isAccountNonLocked()) {

            throw new UnauthorizedException(
                    "Account unavailable");
        }
    }

    // 6. Lock user record

    private void lockUser(Long userId) {

        User user = userRepository
                .findLockedByUserId(userId)
                .orElseThrow(() ->
                    new UnauthorizedException(
                            "Account unavailable"));

        entityManager.refresh(
                user,
                LockModeType.PESSIMISTIC_WRITE);
    }
}