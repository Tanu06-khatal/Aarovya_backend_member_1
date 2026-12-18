package com.aarovya.dto;

public class DependentResponse {

    private PatientProfileResponse patient;
    private PatientRelationshipResponse relationship;

    public DependentResponse() {
    }

    public DependentResponse(
            PatientProfileResponse patient,
            PatientRelationshipResponse relationship) {

        this.patient = patient;
        this.relationship = relationship;
    }

    public PatientProfileResponse getPatient() {
        return patient;
    }

    public void setPatient(PatientProfileResponse patient) {
        this.patient = patient;
    }

    public PatientRelationshipResponse getRelationship() {
        return relationship;
    }

    public void setRelationship(
            PatientRelationshipResponse relationship) {

        this.relationship = relationship;
    }
}