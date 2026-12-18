package com.aarovya.controller;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aarovya.dto.AuditLogResponse;
import com.aarovya.dto.PageResponse;

import com.aarovya.service.AuditLogService;

@RestController
@RequestMapping("/api/v1/patients")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(
            AuditLogService auditLogService) {

        this.auditLogService = auditLogService;
    }

    // 1. Get patient access history

    @GetMapping("/{id}/access-history")
    public ResponseEntity<PageResponse<AuditLogResponse>>
            getAccessHistory(
                @PathVariable("id") Long patientId,
                @RequestParam(
                    name = "page",
                    defaultValue = "0") int page,
                @RequestParam(
                    name = "size",
                    defaultValue = "10") int size) {

        PageResponse<AuditLogResponse> response =
                auditLogService.getAccessHistory(
                        patientId,
                        page,
                        size);

        return ResponseEntity.ok(response);
    }
}