package com.example.time_off_requester_emjcpa.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.time_off_requester_emjcpa.Model.Employee;
import com.example.time_off_requester_emjcpa.Model.VacationRequest;
import com.example.time_off_requester_emjcpa.Model.VacationRequestStatus;
import com.example.time_off_requester_emjcpa.repository.EmployeeRepository;
import com.example.time_off_requester_emjcpa.repository.VacationRequestRepository;

// THis service class handles the main logic for vacation requests made by employees
@Service
public class VacationRequestServiceImpl implements VacationRequestService {

    // It is used to access vacation request that is initialized in database
    @Autowired
    private VacationRequestRepository vacation_RequestRepository;

    // It is used to access employess info in database
    @Autowired
    private EmployeeRepository employee_Repository;

    // this is a method that approves request by managers who actually request by
    // employees for vacation
    @Override
    public VacationRequest create_request(Employee author, LocalDate start, LocalDate end) {

        // Here I am validating that start date is before end date
        if (start.isAfter(end)) {
            throw new IllegalArgumentException("Start date must be before end date.");
        }
        // Here I am validating that dates are not in the past
        if (start.isBefore(LocalDate.now()) || end.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Vacation dates cannot be in the past.");
        }

        // Checking if employee has many vacation days left by checking start and end
        // date into days by max 30 days
        int requested_days = (int) (end.toEpochDay() - start.toEpochDay()) + 1;

        if (author.getEmp_remaining_vac_days() < requested_days) {
            throw new IllegalArgumentException("There are not many vacation days left");

        }

        // I am initializing the new vacation request if days are available
        VacationRequest request = new VacationRequest();
        request.setEmpAuthor(author);
        request.setVacStatus(VacationRequestStatus.PENDING);
        request.setRequestCreateDateTime(LocalDateTime.now());
        request.setVacStartDate(start);
        request.setVacEndDate(end);

        return vacation_RequestRepository.save(request);
    }

    // Approve a vacation request (only managers can do this)
    @Override
    public VacationRequest approave_request(Long requestID, Employee manager) {
        // Here I am actually finding the vaction request ID from database
        VacationRequest request = vacation_RequestRepository.findById(requestID)
                .orElseThrow(() -> new IllegalArgumentException("Request not found"));

        // Here I am Only allow managers to approve vacation request
        if (!"manager".equalsIgnoreCase(manager.getEmp_role())) {
            throw new IllegalArgumentException("Only managers can approve request");
        }

        // I am allowing manager to approve the request that is made by employees
        request.setVacStatus(VacationRequestStatus.APPROVED);
        request.setEmpResolvedBy(manager);

        // I am Subtract the vacation days from the original author's remaining days
        Employee author = request.getEmpAuthor();
        int days = (int) (request.getVacEndDate().toEpochDay() - request.getVacStartDate().toEpochDay()) + 1;
        author.setEmp_remaining_vac_days(author.getEmp_remaining_vac_days() - days);
        employee_Repository.save(author);

        // Save the updated request
        return vacation_RequestRepository.save(request);

    }

    // This method actually rejecting the Vacation request made by manager if the
    // days are not within 30 days
    @Override
    public VacationRequest reject_request(Long requestID, Employee manager) {

        VacationRequest request = vacation_RequestRepository.findById(requestID)
                .orElseThrow(() -> new IllegalArgumentException("Request not found"));

        // this line of code is allowing manager only to dissapprove request
        if (!"manager".equalsIgnoreCase(manager.getEmp_role())) {
            throw new IllegalArgumentException("Only managers can reject requests.");
        }

        // I am Marking the request as rejected and set the manager who resolved it
        request.setVacStatus(VacationRequestStatus.REJECTED);
        request.setEmpResolvedBy(manager);

        // Save the updated request
        return vacation_RequestRepository.save(request);
    }

    // This method focuses on List vacation requests, optionally filtering by
    // employee or status
    @Override
    public List<VacationRequest> listRequests(Optional<Long> employeeId, Optional<VacationRequestStatus> status) {
        if (employeeId.isPresent() && status.isPresent()) {
            // Filter by both employee and status
            return vacation_RequestRepository.findByEmpAuthorEmpIdAndVacStatus(employeeId.get(), status.get());
        } else if (employeeId.isPresent()) {
            // Filter by employee only
            return vacation_RequestRepository.findByEmpAuthorEmpId(employeeId.get());
        } else if (status.isPresent()) {
            // Filter by status only
            return vacation_RequestRepository.findByVacStatus(status.get());
        } else {
            // No filters, return all requests
            return vacation_RequestRepository.findAll();
        }
    }

    // I am actually finding Find vacation requests that overlap with a given date
    // range
    @Override
    public List<VacationRequest> findOverlappingRequests(LocalDate start, LocalDate end) {
        List<VacationRequest> allRequests = vacation_RequestRepository.findAll();
        List<VacationRequest> overlappingRequests = new java.util.ArrayList<>();

        // Check each request to see if it overlaps with the given dates
        for (int i = 0; i < allRequests.size(); i++) {
            VacationRequest vacreq = allRequests.get(i);
            if (!vacreq.getVacEndDate().isBefore(start) && !vacreq.getVacStartDate().isAfter(end)) {
                overlappingRequests.add(vacreq);
            }
        }
        return overlappingRequests;
    }

}
