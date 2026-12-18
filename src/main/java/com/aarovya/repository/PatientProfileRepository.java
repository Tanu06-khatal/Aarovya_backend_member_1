package com.aarovya.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aarovya.entity.PatientProfile;

public interface PatientProfileRepository
        extends JpaRepository<PatientProfile, Long> {

    Optional<PatientProfile> findByUserId(Long userId);
}