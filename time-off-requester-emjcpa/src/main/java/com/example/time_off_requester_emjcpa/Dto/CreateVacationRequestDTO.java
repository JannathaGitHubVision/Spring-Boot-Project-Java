package com.example.time_off_requester_emjcpa.Dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

// This class is used to receive vacation request data from the user.
// This validation annotations make sure the input is correct before processing
public class CreateVacationRequestDTO {
    // This is the start date of the vacation request.
    // @NotNull makes sure the user provides a value.
    // @Pattern checks that the date is in the format YYYY-MM-DD.
    @NotNull
    @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}")
    private String start_date;

    // This is the end date of the vacation request.
    // @NotNull makes sure the user provides a value.
    // @Pattern checks that the date is in the format YYYY-MM-DD.
    @NotNull
    @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}")
    private String end_date;

    // Getters and Setters for both dates
    public String getStart_date() {
        return start_date;
    }

    public void setStart_date(String start_date) {
        this.start_date = start_date;
    }

    public String getEnd_date() {
        return end_date;
    }

    public void setEnd_date(String end_date) {
        this.end_date = end_date;
    }

    
}
