package com.aarovya.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aarovya.entity.EmergencyContact;

public interface EmergencyContactRepository
        extends JpaRepository<EmergencyContact, Long> {

    List<EmergencyContact>
        findByPatientIdOrderByPriorityAscContactIdAsc(
            Long patientId);

    Optional<EmergencyContact> findByContactIdAndPatientId(
            Long contactId,
            Long patientId);
}