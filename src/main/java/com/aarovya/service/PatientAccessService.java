package com.aarovya.service;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aarovya.entity.PatientProfile;
import com.aarovya.entity.Delegation;

import com.aarovya.enums.PatientStatus;
import com.aarovya.enums.RelationshipStatus;
import com.aarovya.enums.DelegationStatus;
import com.aarovya.enums.AuditOutcome;

import com.aarovya.exception.ForbiddenException;

import com.aarovya.repository.PatientProfileRepository;
import com.aarovya.repository.PatientRelationshipRepository;
import com.aarovya.repository.DelegationRepository;

@Service
public class PatientAccessService {

    private final PatientProfileRepository patientRepository;

    private final PatientRelationshipRepository relationshipRepository;

    private final DelegationRepository delegationRepository;

    private final CurrentUserService currentUserService;

    private final AuditLogService auditLogService;

    public PatientAccessService(
            PatientProfileRepository patientRepository,
            PatientRelationshipRepository relationshipRepository,
            DelegationRepository delegationRepository,
            CurrentUserService currentUserService,
            AuditLogService auditLogService) {

        this.patientRepository = patientRepository;
        this.relationshipRepository = relationshipRepository;
        this.delegationRepository = delegationRepository;
        this.currentUserService = currentUserService;
        this.auditLogService = auditLogService;
    }

    // 1. Check patient ownership

    @Transactional(readOnly = true)
    public boolean isOwner(Long patientId) {

        Long userId =
                currentUserService.getCurrentUserId();

        if (!currentUserService.hasRole("PATIENT")) {

            return false;
        }

        PatientProfile patient = patientRepository
                .findById(patientId)
                .orElse(null);

        if (patient == null
                || patient.getStatus() != PatientStatus.ACTIVE) {

            return false;
        }

        return userId.equals(patient.getUserId());
    }

    // 2. Check verified guardian

    @Transactional(readOnly = true)
    public boolean isGuardian(Long patientId) {

        Long userId =
                currentUserService.getCurrentUserId();

        if (!currentUserService.hasRole("PATIENT")) {

            return false;
        }

        return relationshipRepository
                .existsByPatientIdAndGuardianIdAndStatus(
                        patientId,
                        userId,
                        RelationshipStatus.VERIFIED);
    }

    // 3. Check delegation permission

    @Transactional(readOnly = true)
    public boolean hasDelegation(
            Long patientId,
            String permission) {

        Long userId =
                currentUserService.getCurrentUserId();

        // Only patient-role delegates are supported for now

        if (!currentUserService.hasRole("PATIENT")) {

            return false;
        }

        Instant now = Instant.now();

        List<Delegation> delegations =
                delegationRepository
                    .findByPatientIdAndDelegateIdAndStatusAndValidFromLessThanEqualAndExpiresAtAfterAndRevokedAtIsNull(
                            patientId,
                            userId,
                            DelegationStatus.ACTIVE,
                            now,
                            now);

        for (Delegation delegation : delegations) {

            if (delegation.getPermissions() != null
                    && delegation.getPermissions()
                            .contains(permission)) {

                return true;
            }
        }

        return false;
    }

    // 4. Check patient access

    @Transactional(readOnly = true)
    public boolean hasAccess(
            Long patientId,
            String permission) {

        PatientProfile patient = patientRepository
                .findById(patientId)
                .orElse(null);

        if (patient == null
                || patient.getStatus() != PatientStatus.ACTIVE) {

            return false;
        }

        // Patient owner

        if (isOwner(patientId)) {

            return true;
        }

        // Verified guardian

        if (isGuardian(patientId)) {

            return true;
        }

        // Authorized delegate

        return hasDelegation(patientId, permission);
    }

    // 5. Require patient access

    @Transactional(readOnly = true)
    public void requireAccess(
            Long patientId,
            String permission) {

        if (!hasAccess(patientId, permission)) {

            Long userId =
                    currentUserService.getCurrentUserId();

            // Avoid invalid foreign key values in audit log

            Long auditPatientId =
                    patientRepository.existsById(patientId)
                            ? patientId
                            : null;

            auditLogService.logFailure(
                    userId,
                    auditPatientId,
                    "PATIENT",
                    patientId,
                    permission,
                    AuditOutcome.DENIED,
                    "Patient access denied",
                    null,
                    null);

            throw new ForbiddenException(
                    "You do not have permission "
                    + "to access this patient");
        }
    }

    // 6. Require patient ownership

    @Transactional(readOnly = true)
    public void requireOwner(Long patientId) {

        if (!isOwner(patientId)) {

            Long userId =
                    currentUserService.getCurrentUserId();

            Long auditPatientId =
                    patientRepository.existsById(patientId)
                            ? patientId
                            : null;

            auditLogService.logFailure(
                    userId,
                    auditPatientId,
                    "PATIENT",
                    patientId,
                    "OWNER_ACCESS",
                    AuditOutcome.DENIED,
                    "Patient ownership required",
                    null,
                    null);

            throw new ForbiddenException(
                    "Only the patient owner "
                    + "can perform this operation");
        }
    }
}