package com.aarovya.service;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aarovya.dto.CreateEmergencyContactRequest;
import com.aarovya.dto.UpdateEmergencyContactRequest;
import com.aarovya.dto.EmergencyContactResponse;
import com.aarovya.dto.MessageResponse;

import com.aarovya.entity.EmergencyContact;
import com.aarovya.entity.PatientProfile;

import com.aarovya.exception.BadRequestException;
import com.aarovya.exception.ResourceNotFoundException;

import com.aarovya.repository.EmergencyContactRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.LockModeType;

@Service
public class EmergencyContactService {

    private final EmergencyContactRepository contactRepository;

    private final PatientAccessService patientAccessService;

    private final CurrentUserService currentUserService;

    private final AuditLogService auditLogService;

    @PersistenceContext
    private EntityManager entityManager;

    public EmergencyContactService(
            EmergencyContactRepository contactRepository,
            PatientAccessService patientAccessService,
            CurrentUserService currentUserService,
            AuditLogService auditLogService) {

        this.contactRepository = contactRepository;
        this.patientAccessService = patientAccessService;
        this.currentUserService = currentUserService;
        this.auditLogService = auditLogService;
    }

    // 1. Get emergency contacts

    @Transactional
    public List<EmergencyContactResponse> getContacts(
            Long patientId) {

        patientAccessService.requireOwner(patientId);

        List<EmergencyContact> contacts =
                contactRepository
                    .findByPatientIdOrderByPriorityAscContactIdAsc(
                            patientId);

        // Save audit log

        auditLogService.logSuccess(
                currentUserService.getCurrentUserId(),
                patientId,
                "PATIENT",
                patientId,
                "VIEW_EMERGENCY_CONTACTS",
                "Emergency contacts viewed",
                null,
                null);

        return contacts.stream()
                .map(this::toResponse)
                .toList();
    }

    // 2. Add emergency contact

    @Transactional
    public EmergencyContactResponse addContact(
            Long patientId,
            CreateEmergencyContactRequest request) {

        patientAccessService.requireOwner(patientId);

        lockPatient(patientId);

        patientAccessService.requireOwner(patientId);

        EmergencyContact contact =
                new EmergencyContact();

        contact.setPatientId(patientId);

        contact.setContactName(
                request.getContactName().trim());

        contact.setRelationship(
                request.getRelationship().trim());

        contact.setPhoneNumber(
                request.getPhoneNumber());

        contact.setPriority(
                request.getPriority());

        contact.setCreatedAt(Instant.now());

        // Save contact

        EmergencyContact savedContact =
                contactRepository.saveAndFlush(contact);

        // Save audit log

        auditLogService.logSuccess(
                currentUserService.getCurrentUserId(),
                patientId,
                "EMERGENCY_CONTACT",
                savedContact.getContactId(),
                "ADD_EMERGENCY_CONTACT",
                "Emergency contact added",
                null,
                null);

        return toResponse(savedContact);
    }

    // 3. Update emergency contact

    @Transactional
    public EmergencyContactResponse updateContact(
            Long contactId,
            UpdateEmergencyContactRequest request) {

        EmergencyContact contact =
                findContact(contactId);

        Long patientId = contact.getPatientId();

        patientAccessService.requireOwner(patientId);

        lockPatient(patientId);

        patientAccessService.requireOwner(patientId);

        contact = lockContact(contactId);

        // Check whether any field was submitted

        if (request.getContactName() == null
                && request.getRelationship() == null
                && request.getPhoneNumber() == null
                && request.getPriority() == null) {

            throw new BadRequestException(
                    "At least one field must be provided");
        }

        // Update contact name

        if (request.getContactName() != null) {

            contact.setContactName(
                    request.getContactName().trim());
        }

        // Update relationship

        if (request.getRelationship() != null) {

            contact.setRelationship(
                    request.getRelationship().trim());
        }

        // Update phone number

        if (request.getPhoneNumber() != null) {

            contact.setPhoneNumber(
                    request.getPhoneNumber());
        }

        // Update priority

        if (request.getPriority() != null) {

            contact.setPriority(
                    request.getPriority());
        }

        // Save updated contact

        EmergencyContact updatedContact =
                contactRepository.saveAndFlush(contact);

        // Save audit log

        auditLogService.logSuccess(
                currentUserService.getCurrentUserId(),
                patientId,
                "EMERGENCY_CONTACT",
                contactId,
                "UPDATE_EMERGENCY_CONTACT",
                "Emergency contact updated",
                null,
                null);

        return toResponse(updatedContact);
    }

    // 4. Delete emergency contact

    @Transactional
    public MessageResponse deleteContact(
            Long contactId) {

        EmergencyContact contact =
                findContact(contactId);

        Long patientId = contact.getPatientId();

        patientAccessService.requireOwner(patientId);

        lockPatient(patientId);

        patientAccessService.requireOwner(patientId);

        contact = lockContact(contactId);

        // Delete contact

        contactRepository.delete(contact);

        contactRepository.flush();

        // Save audit log

        auditLogService.logSuccess(
                currentUserService.getCurrentUserId(),
                patientId,
                "EMERGENCY_CONTACT",
                contactId,
                "DELETE_EMERGENCY_CONTACT",
                "Emergency contact deleted",
                null,
                null);

        return new MessageResponse(
                "Emergency contact deleted successfully");
    }

    // 5. Find contact

    private EmergencyContact findContact(
            Long contactId) {

        return contactRepository
                .findById(contactId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Emergency contact not found"));
    }

    // 6. Lock patient record

    private void lockPatient(Long patientId) {

        PatientProfile patient = entityManager.find(
                PatientProfile.class,
                patientId,
                LockModeType.PESSIMISTIC_WRITE);

        if (patient == null) {

            throw new ResourceNotFoundException(
                    "Patient profile not found");
        }

        entityManager.refresh(
                patient,
                LockModeType.PESSIMISTIC_WRITE);
    }

    // 7. Lock contact record

    private EmergencyContact lockContact(
            Long contactId) {

        EmergencyContact contact = entityManager.find(
                EmergencyContact.class,
                contactId,
                LockModeType.PESSIMISTIC_WRITE);

        if (contact == null) {

            throw new ResourceNotFoundException(
                    "Emergency contact not found");
        }

        entityManager.refresh(
                contact,
                LockModeType.PESSIMISTIC_WRITE);

        return contact;
    }

    // 8. Convert entity to response

    private EmergencyContactResponse toResponse(
            EmergencyContact contact) {

        return new EmergencyContactResponse(
                contact.getContactId(),
                contact.getPatientId(),
                contact.getContactName(),
                contact.getRelationship(),
                contact.getPhoneNumber(),
                contact.getPriority(),
                contact.getCreatedAt());
    }
}