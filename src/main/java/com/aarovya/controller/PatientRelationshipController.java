package com.aarovya.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aarovya.dto.CreateDependentRequest;
import com.aarovya.dto.DependentResponse;
import com.aarovya.dto.PatientRelationshipResponse;

import com.aarovya.service.PatientRelationshipService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/patients")
public class PatientRelationshipController {

    private final PatientRelationshipService
            patientRelationshipService;

    public PatientRelationshipController(
            PatientRelationshipService
                    patientRelationshipService) {

        this.patientRelationshipService =
                patientRelationshipService;
    }

    // 1. Create dependent patient

    @PostMapping("/{id}/dependents")
    public ResponseEntity<DependentResponse> createDependent(
            @PathVariable("id") Long patientId,
            @Valid @RequestBody CreateDependentRequest request) {

        DependentResponse response =
                patientRelationshipService.createDependent(
                        patientId,
                        request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // 2. Get patient relationships

    @GetMapping("/{id}/relationships")
    public ResponseEntity<List<PatientRelationshipResponse>>
            getRelationships(
                @PathVariable("id") Long patientId) {

        List<PatientRelationshipResponse> response =
                patientRelationshipService.getRelationships(
                        patientId);

        return ResponseEntity.ok(response);
    }
}