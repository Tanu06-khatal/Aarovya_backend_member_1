package com.aarovya.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aarovya.dto.CreatePatientHistoryRequest;
import com.aarovya.dto.UpdatePatientHistoryRequest;
import com.aarovya.dto.PatientHistoryResponse;
import com.aarovya.dto.PageResponse;

import com.aarovya.service.PatientHistoryService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1")
public class PatientHistoryController {

    private final PatientHistoryService patientHistoryService;

    public PatientHistoryController(
            PatientHistoryService patientHistoryService) {

        this.patientHistoryService = patientHistoryService;
    }

    // 1. Get patient history

    @GetMapping("/patients/{id}/health-history")
    public ResponseEntity<PageResponse<PatientHistoryResponse>>
            getHistory(
                @PathVariable("id") Long patientId,
                @RequestParam(name = "page", defaultValue = "0")
                    int page,
                @RequestParam(name = "size", defaultValue = "10")
                    int size) {

        PageResponse<PatientHistoryResponse> response =
                patientHistoryService.getHistory(
                        patientId,
                        page,
                        size);

        return ResponseEntity.ok(response);
    }

    // 2. Add patient history

    @PostMapping("/patients/{id}/health-history")
    public ResponseEntity<PatientHistoryResponse> addHistory(
            @PathVariable("id") Long patientId,
            @Valid @RequestBody CreatePatientHistoryRequest request) {

        PatientHistoryResponse response =
                patientHistoryService.addHistory(
                        patientId,
                        request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // 3. Correct patient history

    @PatchMapping("/health-history/{id}")
    public ResponseEntity<PatientHistoryResponse> updateHistory(
            @PathVariable("id") Long historyId,
            @Valid @RequestBody UpdatePatientHistoryRequest request) {

        PatientHistoryResponse response =
                patientHistoryService.updateHistory(
                        historyId,
                        request);

        return ResponseEntity.ok(response);
    }
}