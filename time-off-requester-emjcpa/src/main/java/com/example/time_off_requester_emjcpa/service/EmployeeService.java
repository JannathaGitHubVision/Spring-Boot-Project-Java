package com.example.time_off_requester_emjcpa.service;

import java.util.List;
import java.util.Optional;

import com.example.time_off_requester_emjcpa.Model.Employee;
import com.example.time_off_requester_emjcpa.Model.VacationRequest;
import com.example.time_off_requester_emjcpa.Model.VacationRequestStatus;

// This interface defines the main services related to employees
public interface EmployeeService {
    // Get all vacation requests for an employee, with an optional filter by status
    List<VacationRequest> getEmployeeRequests(Long empID, Optional<VacationRequestStatus> status);

      // Get the number of vacation days left for an employee
    Integer getRemainingVacationDays(Long empID);

       // Get the Employee object for a given employee ID
    Employee getEmployee(Long empID);

}
