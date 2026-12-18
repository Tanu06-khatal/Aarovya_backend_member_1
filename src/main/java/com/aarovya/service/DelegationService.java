package com.aarovya.service;

import java.time.Instant;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aarovya.dto.CreateDelegationRequest;
import com.aarovya.dto.DelegationResponse;

import com.aarovya.entity.Delegation;
import com.aarovya.entity.PatientProfile;
import com.aarovya.entity.User;
import com.aarovya.entity.Role;

import com.aarovya.enums.DelegationStatus;
import com.aarovya.enums.UserStatus;
import com.aarovya.enums.RoleName;

import com.aarovya.exception.BadRequestException;
import com.aarovya.exception.ConflictException;
import com.aarovya.exception.ResourceNotFoundException;

import com.aarovya.repository.DelegationRepository;
import com.aarovya.repository.UserRepository;
import com.aarovya.repository.RoleRepository;
import com.aarovya.repository.UserRoleRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.LockModeType;

@Service
public class DelegationService {

    private final DelegationRepository delegationRepository;

    private final UserRepository userRepository;

    private final RoleRepository roleRepository;

    private final UserRoleRepository userRoleRepository;

    private final CurrentUserService currentUserService;

    private final PatientAccessService patientAccessService;

    private final AuditLogService auditLogService;

    @PersistenceContext
    private EntityManager entityManager;

    // Supported permissions

    private static final Set<String> ALLOWED_PERMISSIONS =
            Set.of(
                    "VIEW_PROFILE",
                    "UPDATE_PROFILE"
            );

    public DelegationService(
            DelegationRepository delegationRepository,
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserRoleRepository userRoleRepository,
            CurrentUserService currentUserService,
            PatientAccessService patientAccessService,
            AuditLogService auditLogService) {

        this.delegationRepository = delegationRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.currentUserService = currentUserService;
        this.patientAccessService = patientAccessService;
        this.auditLogService = auditLogService;
    }

    // 1. Create delegation

    @Transactional
    public DelegationResponse createDelegation(
            Long patientId,
            CreateDelegationRequest request) {

        // Check patient ownership

        patientAccessService.requireOwner(patientId);

        lockPatient(patientId);

        patientAccessService.requireOwner(patientId);

        Long userId =
                currentUserService.getCurrentUserId();

        Long delegateId =
                request.getDelegateId();

        // Patient cannot delegate access to themselves

        if (userId.equals(delegateId)) {

            throw new BadRequestException(
                    "You cannot delegate access to yourself");
        }

        // Check delegate account

        validateDelegate(delegateId);

        // Check permissions

        validatePermissions(
                request.getPermissions());

        Instant now = Instant.now();

        Instant validFrom =
                request.getValidFrom();

        if (validFrom == null) {

            validFrom = now;
        }

        Instant expiresAt =
                request.getExpiresAt();

        // Check expiration

        if (expiresAt == null
                || !expiresAt.isAfter(now)) {

            throw new BadRequestException(
                    "Expiration date must be in the future");
        }

        if (!expiresAt.isAfter(validFrom)) {

            throw new BadRequestException(
                    "Expiration must be after the start date");
        }

        // Remove duplicate permissions

        List<String> permissions =
                request.getPermissions()
                        .stream()
                        .distinct()
                        .toList();

        // Create delegation

        Delegation delegation =
                new Delegation();

        delegation.setPatientId(patientId);

        delegation.setDelegateId(delegateId);

        delegation.setPermissions(permissions);

        delegation.setValidFrom(validFrom);

        delegation.setExpiresAt(expiresAt);

        delegation.setCreatedBy(userId);

        delegation.setStatus(
                DelegationStatus.ACTIVE);

        delegation.setRevokedAt(null);

        // Save delegation

        Delegation savedDelegation =
                delegationRepository.saveAndFlush(
                        delegation);

        // Save audit log

        auditLogService.logSuccess(
                userId,
                patientId,
                "DELEGATION",
                savedDelegation.getDelegationId(),
                "CREATE_DELEGATION",
                "Delegation created successfully",
                null,
                null);

        return toResponse(savedDelegation);
    }

    // 2. Revoke delegation

    @Transactional
    public DelegationResponse revokeDelegation(
            Long delegationId) {

        Delegation delegation =
                delegationRepository
                        .findById(delegationId)
                        .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Delegation not found"));

        Long patientId =
                delegation.getPatientId();

        // Check patient ownership

        patientAccessService.requireOwner(patientId);

        lockPatient(patientId);

        patientAccessService.requireOwner(patientId);

        // Lock delegation record

        delegation = entityManager.find(
                Delegation.class,
                delegationId,
                LockModeType.PESSIMISTIC_WRITE);

        if (delegation == null) {

            throw new ResourceNotFoundException(
                    "Delegation not found");
        }

        entityManager.refresh(
                delegation,
                LockModeType.PESSIMISTIC_WRITE);

        // Check current status

        if (delegation.getStatus()
                == DelegationStatus.REVOKED) {

            throw new ConflictException(
                    "Delegation is already revoked");
        }

        if (delegation.getStatus()
                == DelegationStatus.EXPIRED
                || !delegation.getExpiresAt()
                        .isAfter(Instant.now())) {

            throw new ConflictException(
                    "Delegation has already expired");
        }

        // Revoke delegation

        delegation.setStatus(
                DelegationStatus.REVOKED);

        delegation.setRevokedAt(
                Instant.now());

        Delegation updatedDelegation =
                delegationRepository.saveAndFlush(
                        delegation);

        // Save audit log

        auditLogService.logSuccess(
                currentUserService.getCurrentUserId(),
                patientId,
                "DELEGATION",
                delegationId,
                "REVOKE_DELEGATION",
                "Delegation revoked successfully",
                null,
                null);

        return toResponse(updatedDelegation);
    }

    // 3. Validate delegate account

    private void validateDelegate(Long delegateId) {

        User delegate = userRepository
                .findById(delegateId)
                .orElseThrow(() ->
                    new BadRequestException(
                            "Delegate account is unavailable"));

        if (delegate.getStatus() != UserStatus.ACTIVE
                || !delegate.isEmailVerified()) {

            throw new BadRequestException(
                    "Delegate account is unavailable");
        }

        // Get patient role

        Role patientRole = roleRepository
                .findByRoleName(RoleName.PATIENT)
                .orElseThrow(() ->
                    new IllegalStateException(
                            "Patient role not found"));

        // Check whether delegate has patient role

        boolean hasPatientRole =
                userRoleRepository
                        .existsByUserIdAndRoleId(
                                delegateId,
                                patientRole.getRoleId());

        if (!hasPatientRole) {

            throw new BadRequestException(
                    "Delegate must have patient role");
        }
    }

    // 4. Validate permissions

    private void validatePermissions(
            List<String> permissions) {

        if (permissions == null
                || permissions.isEmpty()) {

            throw new BadRequestException(
                    "At least one permission is required");
        }

        for (String permission : permissions) {

            if (permission == null
                    || !ALLOWED_PERMISSIONS
                            .contains(permission)) {

                throw new BadRequestException(
                        "Invalid delegation permission");
            }
        }
    }

    // 5. Lock patient record

    private void lockPatient(Long patientId) {

        PatientProfile patient = entityManager.find(
                PatientProfile.class,
                patientId,
                LockModeType.PESSIMISTIC_WRITE);

        if (patient == null) {

            throw new ResourceNotFoundException(
                    "Patient profile not found");
        }

        entityManager.refresh(
                patient,
                LockModeType.PESSIMISTIC_WRITE);
    }

    // 6. Convert entity into response DTO

    private DelegationResponse toResponse(
            Delegation delegation) {

        String status =
                delegation.getStatus().name();

        // Return expired status when time has passed

        if (delegation.getStatus()
                == DelegationStatus.ACTIVE
                && !delegation.getExpiresAt()
                        .isAfter(Instant.now())) {

            status = DelegationStatus.EXPIRED.name();
        }

        return new DelegationResponse(
                delegation.getDelegationId(),
                delegation.getPatientId(),
                delegation.getDelegateId(),
                delegation.getPermissions(),
                delegation.getValidFrom(),
                delegation.getExpiresAt(),
                delegation.getRevokedAt(),
                delegation.getCreatedBy(),
                status);
    }
}