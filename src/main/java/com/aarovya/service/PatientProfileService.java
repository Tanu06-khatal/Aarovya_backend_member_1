package com.aarovya.service;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aarovya.dto.PatientProfileResponse;
import com.aarovya.dto.UpdatePatientProfileRequest;

import com.aarovya.entity.PatientProfile;

import com.aarovya.enums.PatientStatus;

import com.aarovya.exception.ResourceNotFoundException;
import com.aarovya.exception.ConflictException;
import com.aarovya.exception.ForbiddenException;

import com.aarovya.repository.PatientProfileRepository;

@Service
public class PatientProfileService {

    private final PatientProfileRepository patientRepository;

    private final CurrentUserService currentUserService;

    private final PatientAccessService patientAccessService;

    private final AuditLogService auditLogService;

    public PatientProfileService(
            PatientProfileRepository patientRepository,
            CurrentUserService currentUserService,
            PatientAccessService patientAccessService,
            AuditLogService auditLogService) {

        this.patientRepository = patientRepository;
        this.currentUserService = currentUserService;
        this.patientAccessService = patientAccessService;
        this.auditLogService = auditLogService;
    }

    // 1. Get own patient profile

    @Transactional
    public PatientProfileResponse getMyProfile() {

        currentUserService.requireRole("PATIENT");

        Long userId =
                currentUserService.getCurrentUserId();

        PatientProfile patient = patientRepository
                .findByUserId(userId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Patient profile not found"));

        if (patient.getStatus() != PatientStatus.ACTIVE) {

            throw new ForbiddenException(
                    "Patient profile is inactive");
        }

        // Save audit log

        auditLogService.logSuccess(
                userId,
                patient.getPatientId(),
                "PATIENT",
                patient.getPatientId(),
                "VIEW_PROFILE",
                "Patient viewed own profile",
                null,
                null);

        return toResponse(patient);
    }

    // 2. Get patient profile by ID

    @Transactional
    public PatientProfileResponse getPatientById(
            Long patientId) {

        // Check access permission

        patientAccessService.requireAccess(
                patientId,
                "VIEW_PROFILE");

        PatientProfile patient =
                findPatient(patientId);

        Long userId =
                currentUserService.getCurrentUserId();

        // Save audit log

        auditLogService.logSuccess(
                userId,
                patientId,
                "PATIENT",
                patientId,
                "VIEW_PROFILE",
                "Patient profile viewed",
                null,
                null);

        return toResponse(patient);
    }

    // 3. Update patient profile

    @Transactional
    public PatientProfileResponse updatePatient(
            Long patientId,
            UpdatePatientProfileRequest request) {

        // Check update permission

        patientAccessService.requireAccess(
                patientId,
                "UPDATE_PROFILE");

        PatientProfile patient =
                findPatient(patientId);

        // Check profile version

        if (!patient.getVersion()
                .equals(request.getVersion())) {

            throw new ConflictException(
                    "Patient profile has already changed. "
                    + "Please reload the profile");
        }

        // Update full name

        if (request.getFullName() != null) {

            patient.setFullName(
                    request.getFullName().trim());
        }

        // Update date of birth

        if (request.getDateOfBirth() != null) {

            patient.setDateOfBirth(
                    request.getDateOfBirth());
        }

        // Update gender

        if (request.getGender() != null) {

            patient.setGender(
                    request.getGender().trim());
        }

        // Update blood group

        if (request.getBloodGroup() != null) {

            patient.setBloodGroup(
                    request.getBloodGroup());
        }

        // Update address

        if (request.getAddress() != null) {

            patient.setAddress(
                    request.getAddress().trim());
        }

        // Update preferred language

        if (request.getPreferredLanguage() != null) {

            patient.setPreferredLanguage(
                    request.getPreferredLanguage());
        }

        // Update timestamp

        patient.setUpdatedAt(Instant.now());

        // Save updated profile

        PatientProfile updatedPatient =
                patientRepository.saveAndFlush(patient);

        Long userId =
                currentUserService.getCurrentUserId();

        // Save audit log

        auditLogService.logSuccess(
                userId,
                patientId,
                "PATIENT",
                patientId,
                "UPDATE_PROFILE",
                "Patient profile updated",
                null,
                null);

        return toResponse(updatedPatient);
    }

    // 4. Find patient from database

    private PatientProfile findPatient(Long patientId) {

        PatientProfile patient = patientRepository
                .findById(patientId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Patient profile not found"));

        if (patient.getStatus() != PatientStatus.ACTIVE) {

            throw new ForbiddenException(
                    "Patient profile is inactive");
        }

        return patient;
    }

    // 5. Convert entity into response DTO

    private PatientProfileResponse toResponse(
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
}