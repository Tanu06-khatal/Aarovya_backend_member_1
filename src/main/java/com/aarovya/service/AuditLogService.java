package com.aarovya.service;

import java.net.InetAddress;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.aarovya.dto.AuditLogResponse;
import com.aarovya.dto.PageResponse;
import com.aarovya.entity.AuditLog;
import com.aarovya.enums.AuditOutcome;
import com.aarovya.exception.BadRequestException;
import com.aarovya.repository.AuditLogRepository;
import com.aarovya.repository.PatientProfileRepository;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    private final PatientProfileRepository
            patientProfileRepository;

    private final CurrentUserService currentUserService;

    public AuditLogService(
            AuditLogRepository auditLogRepository,
            PatientProfileRepository patientProfileRepository,
            CurrentUserService currentUserService) {

        this.auditLogRepository = auditLogRepository;
        this.patientProfileRepository =
                patientProfileRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public void logSuccess(
            Long actorId,
            Long patientId,
            String resourceType,
            Long resourceId,
            String action,
            String reason,
            String requestId,
            InetAddress ipAddress) {

        saveLog(
                actorId,
                patientId,
                resourceType,
                resourceId,
                action,
                AuditOutcome.SUCCESS,
                reason,
                requestId,
                ipAddress);
    }

    @Transactional(
        propagation = Propagation.REQUIRES_NEW
    )
    public void logFailure(
            Long actorId,
            Long patientId,
            String resourceType,
            Long resourceId,
            String action,
            AuditOutcome outcome,
            String reason,
            String requestId,
            InetAddress ipAddress) {

        if (outcome != AuditOutcome.DENIED
                && outcome != AuditOutcome.FAILURE) {

            throw new IllegalArgumentException(
                    "Invalid failure audit outcome");
        }

        saveLog(
                actorId,
                patientId,
                resourceType,
                resourceId,
                action,
                outcome,
                reason,
                requestId,
                ipAddress);
    }

    private void saveLog(
            Long actorId,
            Long patientId,
            String resourceType,
            Long resourceId,
            String action,
            AuditOutcome outcome,
            String reason,
            String requestId,
            InetAddress ipAddress) {

        AuditLog auditLog = new AuditLog();

        auditLog.setActorId(actorId);
        auditLog.setPatientId(patientId);
        auditLog.setResourceType(resourceType);
        auditLog.setResourceId(resourceId);
        auditLog.setAction(action);
        auditLog.setOutcome(outcome);
        auditLog.setReason(reason);

        auditLog.setRequestId(
                requestId == null || requestId.isBlank()
                        ? UUID.randomUUID().toString()
                        : requestId);

        auditLog.setIpAddress(ipAddress);
        auditLog.setCreatedAt(Instant.now());

        auditLogRepository.save(auditLog);
    }

    @Transactional(readOnly = true)
    public PageResponse<AuditLogResponse> getAccessHistory(
            Long patientId,
            int page,
            int size) {

        if (page < 0 || size < 1 || size > 100) {

            throw new BadRequestException(
                    "Invalid pagination parameters");
        }

        Long currentUserId =
                currentUserService.getCurrentUserId();

        currentUserService.requireRole("PATIENT");

        boolean ownsProfile = patientProfileRepository
                .findByUserId(currentUserId)
                .filter(profile ->
                        profile.getPatientId()
                                .equals(patientId))
                .isPresent();

        if (!ownsProfile) {

            throw new com.aarovya.exception.ForbiddenException(
                    "You cannot access this patient's audit history");
        }

        Page<AuditLog> result = auditLogRepository
                .findByPatientIdOrderByCreatedAtDescAuditIdDesc(
                        patientId,
                        PageRequest.of(page, size));

        List<AuditLogResponse> content =
                result.getContent()
                        .stream()
                        .map(this::toResponse)
                        .toList();

        return new PageResponse<>(
                content,
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.isLast());
    }

    private AuditLogResponse toResponse(AuditLog log) {

        return new AuditLogResponse(
                log.getAuditId(),
                log.getActorId(),
                log.getPatientId(),
                log.getResourceType(),
                log.getResourceId(),
                log.getAction(),
                log.getOutcome().name(),
                log.getReason(),
                log.getRequestId(),
                log.getCreatedAt());
    }
}