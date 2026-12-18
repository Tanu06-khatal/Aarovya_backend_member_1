package com.aarovya.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.*;

public class UpdatePatientHistoryRequest {

    @Size(min = 1, max = 30)
    @Pattern(regexp = ".*\\S.*")
    private String historyType;

    @Size(min = 1, max = 200)
    @Pattern(regexp = ".*\\S.*")
    private String title;

    @Size(min = 1, max = 5000)
    @Pattern(regexp = "(?s).*\\S.*")
    private String description;

    @PastOrPresent
    private LocalDate eventDate;

    public UpdatePatientHistoryRequest() {
    }

    public UpdatePatientHistoryRequest(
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