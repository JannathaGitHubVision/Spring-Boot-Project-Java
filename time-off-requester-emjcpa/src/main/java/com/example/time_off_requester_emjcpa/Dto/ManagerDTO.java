package com.example.time_off_requester_emjcpa.Dto;

import jakarta.validation.constraints.NotNull;

public class ManagerDTO {
    // This class is used to get the manager's ID from the web request
    @NotNull(message = "managerId is required")
    private Long managerId;

    public Long getManagerId() {
        return managerId;
    }

    public void setManagerId(Long managerId) {
        this.managerId = managerId;
    }

}
