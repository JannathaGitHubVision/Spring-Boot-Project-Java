package com.example.time_off_requester_emjcpa.controller;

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

import com.example.time_off_requester_emjcpa.Dto.VacationRequestDTO;
import com.example.time_off_requester_emjcpa.Mappers.VacationRequestMapper;
import com.example.time_off_requester_emjcpa.Model.Employee;
import com.example.time_off_requester_emjcpa.Model.VacationRequest;
import com.example.time_off_requester_emjcpa.Model.VacationRequestStatus;
import com.example.time_off_requester_emjcpa.service.EmployeeService;
import com.example.time_off_requester_emjcpa.service.ManagerService;
import com.example.time_off_requester_emjcpa.service.VacationRequestService;

import jakarta.validation.Valid;

import com.example.time_off_requester_emjcpa.Dto.ManagerDTO;

//This classes handles all the HTTP request for manager-related actions
@RestController
@RequestMapping("/managers")
public class ManagerController {

    // here I am using using ManagerService to work with manager related features
    @Autowired
    private ManagerService managerService;

    // Here I am using Employee Services to get employee information
    @Autowired
    private EmployeeService employeeService;

    // Here I am using Vacation Request Serivce to work with vacation requests
    @Autowired
    private VacationRequestService vacationRequestService;

    // This method shows all the vacation requests and it also has an option to
    // filter the employee with status
    @GetMapping("/requests")
    public List<VacationRequestDTO> GetAllRequests(
            @RequestParam(name = "status", required = false) VacationRequestStatus status) {
        /*
         * I am retrieving all those all vacation requests and that is filtered by
         * status if provided
         * Then I am convering those each VacationRequest to a DTO for the response
         */
        List<VacationRequest> vac_req = managerService.GetAllRequests(Optional.ofNullable(status));
        return vac_req.stream().map(VacationRequestMapper::ToRequestDTO).toList();
    }

    // this method makes sure to get vacation request info from an specific employee
    @GetMapping("/employees/{id}/requests")
    public List<VacationRequestDTO> GetRequestsForEmployee(@PathVariable("id") Long empID) {
        List<VacationRequest> vac_req = managerService.GetRequestsForEmployee(empID);
        return vac_req.stream().map(VacationRequestMapper::ToRequestDTO).toList();
    }

    // This method shows all vacation requests that overlap with a certain date
    // range
    @GetMapping("/requests/overlapping")
    public List<VacationRequestDTO> GetOverlappingRequests(@RequestParam("Start") String start,
            @RequestParam("end") String end) {
        /*
         * I am converting into Dates by retrieving those from request
         * Then I am finding overlapping vacation requests in the given date range
         * Lastly I am converting each vaction request to a DTO for the response.
         */
        LocalDate starDate = LocalDate.parse(start);
        LocalDate endDate = LocalDate.parse(end);
        List<VacationRequest> vac_req = vacationRequestService.findOverlappingRequests(starDate, endDate);
        return vac_req.stream().map(VacationRequestMapper::ToRequestDTO).toList();
    }

    // This method allows to let a manager to approve a vacation request made by
    // employee
    @PostMapping("/requests/{requestId}/approve")
    public ResponseEntity<?> ApproveRequest(
            @PathVariable("requestId") Long requestId,
            @Valid @RequestBody ManagerDTO managerDTO,
            org.springframework.validation.BindingResult bindingResult) {
        // If the managerId is missing or invalid, return a 400 Bad Request with an
        // error message
        if (bindingResult.hasErrors()) {
            String msg = bindingResult.getFieldErrors().stream()
                    .map(e -> e.getField() + ": " + e.getDefaultMessage())
                    .findFirst().orElse("Validation error");
            return ResponseEntity.badRequest().body(msg);
        }
        try {
            // Get the manager's employee record using the provided managerId
            Employee manager = employeeService.getEmployee(managerDTO.getManagerId());
            // Try to approve the vacation request with the given requestId and manager
            VacationRequest vac_updated = vacationRequestService.approave_request(requestId, manager);
            // If successful, return the updated vacation request as a DTO
            return ResponseEntity.ok(VacationRequestMapper.ToRequestDTO(vac_updated));
        } catch (IllegalArgumentException ex) {
            // If there is a business logic error (like not a manager), return a 400 Bad
            // Request with the error message
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

}
