package com.aarovya.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import com.aarovya.entity.Consent;
import com.aarovya.enums.ConsentStatus;

import jakarta.persistence.LockModeType;

public interface ConsentRepository
        extends JpaRepository<Consent, Long> {

    List<Consent> findByPatientIdOrderByGrantedAtDesc(
            Long patientId);

    List<Consent> findByRecipientId(
            Long recipientId);

    Optional<Consent> findByConsentIdAndPatientId(
            Long consentId,
            Long patientId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Consent> findLockedByConsentId(
            Long consentId);

    List<Consent>
        findByPatientIdAndRecordIdAndRecipientIdAndStatusAndGrantedAtLessThanEqualAndExpiresAtAfterAndRevokedAtIsNull(
            Long patientId,
            Long recordId,
            Long recipientId,
            ConsentStatus status,
            Instant grantedAt,
            Instant currentTime);
}