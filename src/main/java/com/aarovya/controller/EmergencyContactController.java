package com.aarovya.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aarovya.dto.CreateEmergencyContactRequest;
import com.aarovya.dto.UpdateEmergencyContactRequest;
import com.aarovya.dto.EmergencyContactResponse;
import com.aarovya.dto.MessageResponse;

import com.aarovya.service.EmergencyContactService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1")
public class EmergencyContactController {

    private final EmergencyContactService emergencyContactService;

    public EmergencyContactController(
            EmergencyContactService emergencyContactService) {

        this.emergencyContactService = emergencyContactService;
    }

    // 1. Get emergency contacts

    @GetMapping("/patients/{id}/emergency-contacts")
    public ResponseEntity<List<EmergencyContactResponse>>
            getContacts(
                @PathVariable("id") Long patientId) {

        List<EmergencyContactResponse> response =
                emergencyContactService.getContacts(patientId);

        return ResponseEntity.ok(response);
    }

    // 2. Add emergency contact

    @PostMapping("/patients/{id}/emergency-contacts")
    public ResponseEntity<EmergencyContactResponse> addContact(
            @PathVariable("id") Long patientId,
            @Valid @RequestBody CreateEmergencyContactRequest request) {

        EmergencyContactResponse response =
                emergencyContactService.addContact(
                        patientId,
                        request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // 3. Update emergency contact

    @PatchMapping("/emergency-contacts/{id}")
    public ResponseEntity<EmergencyContactResponse> updateContact(
            @PathVariable("id") Long contactId,
            @Valid @RequestBody UpdateEmergencyContactRequest request) {

        EmergencyContactResponse response =
                emergencyContactService.updateContact(
                        contactId,
                        request);

        return ResponseEntity.ok(response);
    }

    // 4. Delete emergency contact

    @DeleteMapping("/emergency-contacts/{id}")
    public ResponseEntity<MessageResponse> deleteContact(
            @PathVariable("id") Long contactId) {

        MessageResponse response =
                emergencyContactService.deleteContact(contactId);

        return ResponseEntity.ok(response);
    }
}