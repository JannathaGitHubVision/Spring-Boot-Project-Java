package com.example.time_off_requester_emjcpa.Dto;

// DTO for transferring vacation request 
// data between layers (controller, service, etc.)

public class VacationRequestDTO {
    private Long ID;
    private Long author;
    private String status;
    private String request_created_at;
    private String Vac_start_date;
    private String Vac_end_date;
    private Long resolved_by;

    // Getters and Setters for each variable.
    public Long getID() {
        return ID;
    }

    public void setID(Long iD) {
        ID = iD;
    }

    public Long getAuthor() {
        return author;
    }

    public void setAuthor(Long author) {
        this.author = author;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRequest_created_at() {
        return request_created_at;
    }

    public void setRequest_created_at(String request_created_at) {
        this.request_created_at = request_created_at;
    }

    public String getVac_start_date() {
        return Vac_start_date;
    }

    public void setVac_start_date(String vac_start_date) {
        Vac_start_date = vac_start_date;
    }

    public String getVac_end_date() {
        return Vac_end_date;
    }

    public void setVac_end_date(String vac_end_date) {
        Vac_end_date = vac_end_date;
    }

    public Long getResolved_by() {
        return resolved_by;
    }

    public void setResolved_by(Long resolved_by) {
        this.resolved_by = resolved_by;
    }

}
