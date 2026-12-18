package com.aarovya.repository;

import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aarovya.entity.Delegation;
import com.aarovya.enums.DelegationStatus;

public interface DelegationRepository
        extends JpaRepository<Delegation, Long> {

    List<Delegation> findByPatientId(Long patientId);

    List<Delegation> findByDelegateId(Long delegateId);

    List<Delegation>
        findByPatientIdAndDelegateIdAndStatusAndValidFromLessThanEqualAndExpiresAtAfterAndRevokedAtIsNull(
            Long patientId,
            Long delegateId,
            DelegationStatus status,
            Instant validFrom,
            Instant currentTime);
}