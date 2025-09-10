package com.example.time_off_requester_emjcpa.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.example.time_off_requester_emjcpa.Model.Employee;
import com.example.time_off_requester_emjcpa.Model.VacationRequest;
import com.example.time_off_requester_emjcpa.Model.VacationRequestStatus;

// This interface defines the main actions for handling vacation requests in the system.
// By using an interface, we can easily change or test the logic later.
public interface VacationRequestService {

    // I created a new vacation request for an employees
    VacationRequest create_request(Employee author, LocalDate start, LocalDate end);

    // I am allowing approve a request that is made by managers
    VacationRequest approave_request(Long requestID, Employee manger);

    // I am rejecting the vation request that is also made by managers
    VacationRequest reject_request(Long requestID, Employee manager);

    // I am allowing to filter the request and vacation status 
    List<VacationRequest> listRequests(Optional<Long> employeeId, Optional<VacationRequestStatus> status);

    // I am finding vacation requests that overlap with a given date range
    List<VacationRequest> findOverlappingRequests(LocalDate start, LocalDate end);
}
