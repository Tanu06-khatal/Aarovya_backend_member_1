package com.aarovya.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.aarovya.entity.PatientHistory;

public interface PatientHistoryRepository
        extends JpaRepository<PatientHistory, Long> {

    Page<PatientHistory>
        findByPatientIdOrderByCreatedAtDescHistoryIdDesc(
            Long patientId,
            Pageable pageable);

    Optional<PatientHistory> findByHistoryIdAndPatientId(
            Long historyId,
            Long patientId);

    boolean existsByPreviousHistoryId(
            Long previousHistoryId);
}