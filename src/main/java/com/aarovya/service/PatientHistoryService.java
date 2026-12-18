package com.aarovya.service;

import java.time.Instant;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aarovya.dto.CreatePatientHistoryRequest;
import com.aarovya.dto.UpdatePatientHistoryRequest;
import com.aarovya.dto.PatientHistoryResponse;
import com.aarovya.dto.PageResponse;

import com.aarovya.entity.PatientHistory;
import com.aarovya.entity.PatientProfile;

import com.aarovya.exception.BadRequestException;
import com.aarovya.exception.ConflictException;
import com.aarovya.exception.ResourceNotFoundException;

import com.aarovya.repository.PatientHistoryRepository;
import com.aarovya.repository.PatientProfileRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.LockModeType;

@Service
public class PatientHistoryService {

    private final PatientHistoryRepository historyRepository;

    private final PatientProfileRepository patientRepository;

    private final PatientAccessService patientAccessService;

    private final CurrentUserService currentUserService;

    private final AuditLogService auditLogService;

    @PersistenceContext
    private EntityManager entityManager;

    public PatientHistoryService(
            PatientHistoryRepository historyRepository,
            PatientProfileRepository patientRepository,
            PatientAccessService patientAccessService,
            CurrentUserService currentUserService,
            AuditLogService auditLogService) {

        this.historyRepository = historyRepository;
        this.patientRepository = patientRepository;
        this.patientAccessService = patientAccessService;
        this.currentUserService = currentUserService;
        this.auditLogService = auditLogService;
    }

    // 1. Get patient history

    @Transactional
    public PageResponse<PatientHistoryResponse> getHistory(
            Long patientId,
            int page,
            int size) {

        if (page < 0 || size < 1 || size > 100) {

            throw new BadRequestException(
                    "Invalid page or size");
        }

        // Check patient ownership

        patientAccessService.requireOwner(patientId);

        // Get history from database

        Page<PatientHistory> historyPage =
                historyRepository
                    .findByPatientIdOrderByCreatedAtDescHistoryIdDesc(
                            patientId,
                            PageRequest.of(page, size));

        Page<PatientHistoryResponse> responsePage =
                historyPage.map(this::toResponse);

        // Save audit log

        auditLogService.logSuccess(
                currentUserService.getCurrentUserId(),
                patientId,
                "PATIENT",
                patientId,
                "VIEW_HISTORY",
                "Patient history viewed",
                null,
                null);

        return new PageResponse<>(
                responsePage.getContent(),
                responsePage.getNumber(),
                responsePage.getSize(),
                responsePage.getTotalElements(),
                responsePage.getTotalPages(),
                responsePage.isLast());
    }

    // 2. Add patient history

    @Transactional
    public PatientHistoryResponse addHistory(
            Long patientId,
            CreatePatientHistoryRequest request) {

        patientAccessService.requireOwner(patientId);

        lockPatient(patientId);

        patientAccessService.requireOwner(patientId);

        Long userId =
                currentUserService.getCurrentUserId();

        PatientHistory history = new PatientHistory();

        history.setPatientId(patientId);

        history.setPreviousHistoryId(null);

        history.setHistoryType(
                request.getHistoryType().trim());

        history.setTitle(
                request.getTitle().trim());

        history.setDescription(
                request.getDescription().trim());

        history.setEventDate(
                request.getEventDate());

        history.setCreatedBy(userId);

        history.setCreatedAt(Instant.now());

        // Save history

        PatientHistory savedHistory =
                historyRepository.saveAndFlush(history);

        // Save audit log

        auditLogService.logSuccess(
                userId,
                patientId,
                "PATIENT_HISTORY",
                savedHistory.getHistoryId(),
                "ADD_HISTORY",
                "Patient history added",
                null,
                null);

        return toResponse(savedHistory);
    }

    // 3. Correct patient history

    @Transactional
    public PatientHistoryResponse updateHistory(
            Long historyId,
            UpdatePatientHistoryRequest request) {

        PatientHistory oldHistory = historyRepository
                .findById(historyId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Patient history not found"));

        Long patientId =
                oldHistory.getPatientId();

        patientAccessService.requireOwner(patientId);

        // Lock patient before adding correction

        lockPatient(patientId);

        patientAccessService.requireOwner(patientId);

        // Check whether history already has a correction

        if (historyRepository
                .existsByPreviousHistoryId(historyId)) {

            throw new ConflictException(
                    "This history has already been corrected. "
                    + "Please select the latest history record");
        }

        // Check whether any field was submitted

        if (request.getHistoryType() == null
                && request.getTitle() == null
                && request.getDescription() == null
                && request.getEventDate() == null) {

            throw new BadRequestException(
                    "At least one field must be provided");
        }

        Long userId =
                currentUserService.getCurrentUserId();

        // Create new corrected history

        PatientHistory newHistory =
                new PatientHistory();

        newHistory.setPatientId(patientId);

        newHistory.setPreviousHistoryId(historyId);

        // Update history type

        if (request.getHistoryType() != null) {

            newHistory.setHistoryType(
                    request.getHistoryType().trim());

        } else {

            newHistory.setHistoryType(
                    oldHistory.getHistoryType());
        }

        // Update title

        if (request.getTitle() != null) {

            newHistory.setTitle(
                    request.getTitle().trim());

        } else {

            newHistory.setTitle(
                    oldHistory.getTitle());
        }

        // Update description

        if (request.getDescription() != null) {

            newHistory.setDescription(
                    request.getDescription().trim());

        } else {

            newHistory.setDescription(
                    oldHistory.getDescription());
        }

        // Update event date

        if (request.getEventDate() != null) {

            newHistory.setEventDate(
                    request.getEventDate());

        } else {

            newHistory.setEventDate(
                    oldHistory.getEventDate());
        }

        newHistory.setCreatedBy(userId);

        newHistory.setCreatedAt(Instant.now());

        // Save corrected record

        PatientHistory savedHistory =
                historyRepository.saveAndFlush(newHistory);

        // Save audit log

        auditLogService.logSuccess(
                userId,
                patientId,
                "PATIENT_HISTORY",
                savedHistory.getHistoryId(),
                "CORRECT_HISTORY",
                "Patient history corrected",
                null,
                null);

        return toResponse(savedHistory);
    }

    // 4. Lock patient record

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

    // 5. Convert entity to response

    private PatientHistoryResponse toResponse(
            PatientHistory history) {

        return new PatientHistoryResponse(
                history.getHistoryId(),
                history.getPatientId(),
                history.getPreviousHistoryId(),
                history.getHistoryType(),
                history.getTitle(),
                history.getDescription(),
                history.getEventDate(),
                history.getCreatedBy(),
                history.getCreatedAt());
    }
}