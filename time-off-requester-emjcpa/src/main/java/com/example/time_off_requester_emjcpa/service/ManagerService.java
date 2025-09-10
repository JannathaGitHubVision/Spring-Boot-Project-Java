package com.example.time_off_requester_emjcpa.service;

import com.example.time_off_requester_emjcpa.Model.VacationRequestStatus;
import com.example.time_off_requester_emjcpa.Model.Employee;
import com.example.time_off_requester_emjcpa.Model.VacationRequest;
import java.util.Optional;
import java.util.List;

// THis interface will be using main services for a manager to perform
public interface ManagerService {

    // I am getting all the vacation requests, by providing an option to filter those status
    List<VacationRequest> GetAllRequests(Optional<VacationRequestStatus> status);

    // I am getting all the information about a employee using employee ID
    Employee GetEmployeeInfo (Long empID);

    // I am getting all the vacation request info made by employee
    List<VacationRequest> GetRequestsForEmployee(Long empID);

    // I am actually finding vacation request that overlap with each other
    List<VacationRequest> GetOverlappingRequests();

    // I am allowing manager to update the request status to approve or reject those request.
    VacationRequest UpdateRequestStatus(Long requestID, boolean approve, Employee manager);
}
