package com.aarovya.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import com.aarovya.entity.AuthSession;

import jakarta.persistence.LockModeType;

public interface AuthSessionRepository
        extends JpaRepository<AuthSession, Long> {

    Optional<AuthSession> findByTokenHash(String tokenHash);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AuthSession> findLockedBySessionId(Long sessionId);

    List<AuthSession> findByUserIdAndRevokedAtIsNull(
            Long userId);

    boolean existsBySessionIdAndUserIdAndRevokedAtIsNullAndExpiresAtAfter(
            Long sessionId,
            Long userId,
            Instant currentTime);
}