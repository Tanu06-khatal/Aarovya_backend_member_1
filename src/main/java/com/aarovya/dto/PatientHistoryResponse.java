package com.aarovya.dto;

import java.time.LocalDate;
import java.time.Instant;

public class PatientHistoryResponse {

    private Long historyId;
    private Long patientId;
    private Long previousHistoryId;
    private String historyType;
    private String title;
    private String description;
    private LocalDate eventDate;
    private Long createdBy;
    private Instant createdAt;

    public PatientHistoryResponse() {
    }

    public PatientHistoryResponse(
            Long historyId, Long patientId,
            Long previousHistoryId, String historyType,
            String title, String description,
            LocalDate eventDate, Long createdBy,
            Instant createdAt) {

        this.historyId = historyId;
        this.patientId = patientId;
        this.previousHistoryId = previousHistoryId;
        this.historyType = historyType;
        this.title = title;
        this.description = description;
        this.eventDate = eventDate;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
    }

    public Long getHistoryId() {
        return historyId;
    }

    public void setHistoryId(Long historyId) {
        this.historyId = historyId;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public Long getPreviousHistoryId() {
        return previousHistoryId;
    }

    public void setPreviousHistoryId(Long previousHistoryId) {
        this.previousHistoryId = previousHistoryId;
    }

    public String getHistoryType() {
        return historyType;
    }

    public void setHistoryType(String historyType) {
        this.historyType = historyType;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getEventDate() {
        return eventDate;
    }

    public void setEventDate(LocalDate eventDate) {
        this.eventDate = eventDate;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}