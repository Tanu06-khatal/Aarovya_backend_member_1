package com.aarovya.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aarovya.dto.CreateDelegationRequest;
import com.aarovya.dto.DelegationResponse;

import com.aarovya.service.DelegationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1")
public class DelegationController {

    private final DelegationService delegationService;

    public DelegationController(
            DelegationService delegationService) {

        this.delegationService = delegationService;
    }

    // 1. Create delegation

    @PostMapping("/patients/{id}/delegations")
    public ResponseEntity<DelegationResponse> createDelegation(
            @PathVariable("id") Long patientId,
            @Valid @RequestBody CreateDelegationRequest request) {

        DelegationResponse response =
                delegationService.createDelegation(
                        patientId,
                        request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // 2. Revoke delegation

    @PostMapping("/delegations/{id}/revoke")
    public ResponseEntity<DelegationResponse> revokeDelegation(
            @PathVariable("id") Long delegationId) {

        DelegationResponse response =
                delegationService.revokeDelegation(
                        delegationId);

        return ResponseEntity.ok(response);
    }
}