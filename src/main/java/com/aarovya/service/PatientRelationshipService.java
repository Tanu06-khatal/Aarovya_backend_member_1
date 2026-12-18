package com.aarovya.service;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aarovya.dto.CreateDependentRequest;
import com.aarovya.dto.DependentResponse;
import com.aarovya.dto.PatientProfileResponse;
import com.aarovya.dto.PatientRelationshipResponse;

import com.aarovya.entity.PatientProfile;
import com.aarovya.entity.PatientRelationship;

import com.aarovya.enums.PatientStatus;
import com.aarovya.enums.RelationshipStatus;

import com.aarovya.repository.PatientProfileRepository;
import com.aarovya.repository.PatientRelationshipRepository;

@Service
public class PatientRelationshipService {

    private final PatientProfileRepository patientRepository;

    private final PatientRelationshipRepository relationshipRepository;

    private final CurrentUserService currentUserService;

    private final PatientAccessService patientAccessService;

    private final AuditLogService auditLogService;

    public PatientRelationshipService(
            PatientProfileRepository patientRepository,
            PatientRelationshipRepository relationshipRepository,
            CurrentUserService currentUserService,
            PatientAccessService patientAccessService,
            AuditLogService auditLogService) {

        this.patientRepository = patientRepository;
        this.relationshipRepository = relationshipRepository;
        this.currentUserService = currentUserService;
        this.patientAccessService = patientAccessService;
        this.auditLogService = auditLogService;
    }

    // 1. Create dependent patient

    @Transactional
    public DependentResponse createDependent(
            Long patientId,
            CreateDependentRequest request) {

        // Check patient ownership

        patientAccessService.requireOwner(patientId);

        Long guardianId =
                currentUserService.getCurrentUserId();

        Instant now = Instant.now();

        // Create dependent profile

        PatientProfile dependent =
                new PatientProfile();

        dependent.setUserId(null);

        dependent.setFullName(
                request.getFullName().trim());

        dependent.setDateOfBirth(
                request.getDateOfBirth());

        dependent.setGender(
                request.getGender());

        dependent.setBloodGroup(
                request.getBloodGroup());

        dependent.setPreferredLanguage(
                request.getPreferredLanguage());

        dependent.setStatus(
                PatientStatus.ACTIVE);

        dependent.setCreatedAt(now);

        dependent.setUpdatedAt(now);

        // Save dependent profile

        PatientProfile savedDependent =
                patientRepository.saveAndFlush(dependent);

        // Create guardian relationship

        PatientRelationship relationship =
                new PatientRelationship();

        relationship.setPatientId(
                savedDependent.getPatientId());

        relationship.setGuardianId(guardianId);

        relationship.setRelationshipType(
                request.getRelationshipType().trim());

        relationship.setStatus(
                RelationshipStatus.PENDING);

        relationship.setVerifiedBy(null);

        relationship.setVerifiedAt(null);

        relationship.setCreatedAt(now);

        // Save relationship

        PatientRelationship savedRelationship =
                relationshipRepository.saveAndFlush(
                        relationship);

        // Save audit log

        auditLogService.logSuccess(
                guardianId,
                savedDependent.getPatientId(),
                "PATIENT_RELATIONSHIP",
                savedRelationship.getRelationshipId(),
                "CREATE_DEPENDENT",
                "Dependent profile created",
                null,
                null);

        // Return response

        return new DependentResponse(
                toPatientResponse(savedDependent),
                toRelationshipResponse(savedRelationship));
    }

    // 2. Get patient relationships

    @Transactional
    public List<PatientRelationshipResponse> getRelationships(
            Long patientId) {

        // Only patient owner can view this list

        patientAccessService.requireOwner(patientId);

        List<PatientRelationship> relationships =
                relationshipRepository
                        .findByPatientId(patientId);

        // Save audit log

        auditLogService.logSuccess(
                currentUserService.getCurrentUserId(),
                patientId,
                "PATIENT",
                patientId,
                "VIEW_RELATIONSHIPS",
                "Patient relationships viewed",
                null,
                null);

        return relationships.stream()
                .map(this::toRelationshipResponse)
                .toList();
    }

    // 3. Convert patient entity to DTO

    private PatientProfileResponse toPatientResponse(
            PatientProfile patient) {

        return new PatientProfileResponse(
                patient.getPatientId(),
                patient.getUserId(),
                patient.getFullName(),
                patient.getDateOfBirth(),
                patient.getGender(),
                patient.getBloodGroup(),
                patient.getAddress(),
                patient.getPreferredLanguage(),
                patient.getStatus().name(),
                patient.getVersion(),
                patient.getCreatedAt(),
                patient.getUpdatedAt());
    }

    // 4. Convert relationship entity to DTO

    private PatientRelationshipResponse toRelationshipResponse(
            PatientRelationship relationship) {

        return new PatientRelationshipResponse(
                relationship.getRelationshipId(),
                relationship.getPatientId(),
                relationship.getGuardianId(),
                relationship.getRelationshipType(),
                relationship.getStatus().name(),
                relationship.getVerifiedBy(),
                relationship.getVerifiedAt(),
                relationship.getCreatedAt());
    }
}