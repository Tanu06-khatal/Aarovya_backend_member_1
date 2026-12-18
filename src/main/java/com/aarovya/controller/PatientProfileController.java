package com.aarovya.controller;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aarovya.dto.PatientProfileResponse;
import com.aarovya.dto.UpdatePatientProfileRequest;

import com.aarovya.service.PatientProfileService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/patients")
public class PatientProfileController {

    private final PatientProfileService patientProfileService;

    public PatientProfileController(
            PatientProfileService patientProfileService) {

        this.patientProfileService = patientProfileService;
    }

    // 1. Get own patient profile

    @GetMapping("/me")
    public ResponseEntity<PatientProfileResponse> getMyProfile() {

        PatientProfileResponse response =
                patientProfileService.getMyProfile();

        return ResponseEntity.ok(response);
    }

    // 2. Get patient profile by ID

    @GetMapping("/{id}")
    public ResponseEntity<PatientProfileResponse> getPatientById(
            @PathVariable("id") Long patientId) {

        PatientProfileResponse response =
                patientProfileService.getPatientById(patientId);

        return ResponseEntity.ok(response);
    }

    // 3. Update patient profile

    @PatchMapping("/{id}")
    public ResponseEntity<PatientProfileResponse> updatePatient(
            @PathVariable("id") Long patientId,
            @Valid @RequestBody UpdatePatientProfileRequest request) {

        PatientProfileResponse response =
                patientProfileService.updatePatient(
                        patientId,
                        request);

        return ResponseEntity.ok(response);
    }
}