package com.aarovya.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.aarovya.entity.AuditLog;

public interface AuditLogRepository
        extends JpaRepository<AuditLog, Long> {

    Page<AuditLog>
        findByPatientIdOrderByCreatedAtDescAuditIdDesc(
            Long patientId,
            Pageable pageable);
}