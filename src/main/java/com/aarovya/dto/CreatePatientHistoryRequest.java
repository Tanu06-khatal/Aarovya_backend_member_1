package com.aarovya.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.*;

public class CreatePatientHistoryRequest {

    @NotBlank(message = "History type is required")
    @Size(max = 30)
    private String historyType;

    @NotBlank(message = "Title is required")
    @Size(max = 200)
    private String title;

    @NotBlank(message = "Description is required")
    @Size(max = 5000)
    private String description;

    @PastOrPresent(message = "Event date cannot be in the future")
    private LocalDate eventDate;

    public CreatePatientHistoryRequest() {
    }

    public CreatePatientHistoryRequest(
            String historyType, String title,
            String description, LocalDate eventDate) {

        this.historyType = historyType;
        this.title = title;
        this.description = description;
        this.eventDate = eventDate;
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
}