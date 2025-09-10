package com.example.time_off_requester_emjcpa.controller;
//
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.time_off_requester_emjcpa.Dto.LeaveRequestDTO;
import com.example.time_off_requester_emjcpa.Dto.VacationRequestDTO;
import com.example.time_off_requester_emjcpa.Mappers.VacationRequestMapper;
import com.example.time_off_requester_emjcpa.Model.Employee;
import com.example.time_off_requester_emjcpa.Model.VacationRequest;
import com.example.time_off_requester_emjcpa.Model.VacationRequestStatus;
import com.example.time_off_requester_emjcpa.service.EmployeeService;
import com.example.time_off_requester_emjcpa.service.VacationRequestService;

import jakarta.validation.Valid;

// This controller is all about handling all the HTTP requests that is related to employees
@RestController
@RequestMapping("/employees")
public class EmployeeController {
    // This makes use the employee service to get employee data
    @Autowired
    private EmployeeService employeeService;

    // This makes use the vacation request service to handle vacation requests
    @Autowired
    private VacationRequestService vacationRequestService;

    // It gets all vacation requests for an employee along with an optional status
    // filter
    @GetMapping("/{id}/request")
    public List<VacationRequestDTO> GetEmployeeResults(
            @PathVariable("id") Long empID,
            @Valid @RequestParam(name = "status", required = false) VacationRequestStatus status) {

        // It Gets the list of vacation requests for the employee, filtered by status if
        // it is provided
        List<VacationRequest> vac_req = employeeService.getEmployeeRequests(empID, Optional.ofNullable(status));

        // Here I am allowing to convert each VacationRequest to a DTO for the response
        return vac_req.stream().map(VacationRequestMapper::ToRequestDTO).toList();
    }

    // This makes sure to get the number of vacation days that are left for an
    // employee
    @GetMapping("/{id}/remaining-days")
    public ResponseEntity<Integer> getRemainingVacationDays(@PathVariable("id") Long empID) {
        // I am getting the remaining vacation days for the employee
        Integer days = employeeService.getRemainingVacationDays(empID);

        return ResponseEntity.ok(days);
    }

    // this creates a new vacation request for an employee
    @PostMapping("/{id}/requests")
    public ResponseEntity<?> CreateVacationRequest(@PathVariable("id") Long empId,
            @Valid @RequestBody LeaveRequestDTO request) {
        // Validate input
        if (request.getStartDate() == null || request.getEndDate() == null) {
            return ResponseEntity.badRequest().body("start_date and end_date are required.");
        }
        LocalDate start, end;
        try {
            start = LocalDate.parse(request.getStartDate());
            end = LocalDate.parse(request.getEndDate());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("start_date or end_date format is invalid. Use YYYY-MM-DD.");
        }
        Employee employee = employeeService.getEmployee(empId);
        VacationRequest vac_created = vacationRequestService.create_request(employee, start, end);
        return ResponseEntity.ok(VacationRequestMapper.ToRequestDTO(vac_created));
    }

}
