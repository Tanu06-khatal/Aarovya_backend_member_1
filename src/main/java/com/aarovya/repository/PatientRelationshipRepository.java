package com.aarovya.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aarovya.entity.PatientRelationship;
import com.aarovya.enums.RelationshipStatus;

public interface PatientRelationshipRepository
        extends JpaRepository<PatientRelationship, Long> {

    List<PatientRelationship> findByPatientId(
            Long patientId);

    Optional<PatientRelationship> findByPatientIdAndGuardianId(
            Long patientId,
            Long guardianId);

    boolean existsByPatientIdAndGuardianIdAndStatus(
            Long patientId,
            Long guardianId,
            RelationshipStatus status);
}