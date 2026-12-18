package com.aarovya.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import com.aarovya.entity.AuthFactor;
import com.aarovya.enums.FactorType;
import com.aarovya.enums.FactorStatus;

import jakarta.persistence.LockModeType;

public interface AuthFactorRepository
        extends JpaRepository<AuthFactor, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AuthFactor> findLockedByFactorId(Long factorId);

    List<AuthFactor> findByUserIdAndFactorTypeAndStatus(
            Long userId,
            FactorType factorType,
            FactorStatus status);

    Optional<AuthFactor> findByChallengeHashAndFactorType(
            String challengeHash,
            FactorType factorType);
}