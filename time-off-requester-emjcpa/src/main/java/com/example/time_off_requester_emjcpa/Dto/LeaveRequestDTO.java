package com.example.time_off_requester_emjcpa.Dto;

// This class is used to transfer data when an employee requests vacation/leave.
// It contains the start and end dates for the requested leave.
// The fields are validated to make sure they are present and in the correct format (YYYY-MM-DD).

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.*;

public class LeaveRequestDTO {
    // The date when the leave starts. Must be provided and in YYYY-MM-DD format.
    @NotNull(message = "start_date is required")
    @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}", message = "start_date must be in YYYY-MM-DD format")
    private String startDate;

    // The date when the leave ends. Must be provided and in YYYY-MM-DD format.
    @NotNull(message = "end_date is required")
    @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}", message = "end_date must be in YYYY-MM-DD format")
    private String endDate;

    // Getter and setter for startDate
    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    // Getter and setter for endDate
    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }
}