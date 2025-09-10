package com.example.time_off_requester_emjcpa.service;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.time_off_requester_emjcpa.Model.Employee;
import com.example.time_off_requester_emjcpa.Model.VacationRequest;
import com.example.time_off_requester_emjcpa.Model.VacationRequestStatus;
import com.example.time_off_requester_emjcpa.repository.EmployeeRepository;
import com.example.time_off_requester_emjcpa.repository.VacationRequestRepository;

// this classes focuses on actual logic funtionality for manager's service.
@Service
public class ManagerServiceImpl implements ManagerService {
    // It is used to access vacation request in the database
    @Autowired
    private VacationRequestRepository vacationRequestRepository;

    // It is used to access employee data in the database
    @Autowired
    private EmployeeRepository employeeRepository;

    // In this method I am retrieving all the employees informatio by providing the
    // filtered status for manaagers
    @Override
    public List<VacationRequest> GetAllRequests(Optional<VacationRequestStatus> status) {
        if (status.isPresent()) {
            // Return requests with the given status
            return vacationRequestRepository.findByVacStatus(status.get());
        } else {
            // Otherwise return all requests
            return vacationRequestRepository.findAll();
        }
    }

    // Getting those employee information based on employee ID.
    @Override
    public Employee GetEmployeeInfo(Long empID) {
        Employee employee = employeeRepository.findById(empID).orElse(null);

        if (employee == null) {
            throw new IllegalArgumentException("Employee Not found");
        }

        return employee;
    }

    // Getting those all vacation request made by specific emplyee
    @Override
    public List<VacationRequest> GetRequestsForEmployee(Long empID) {
        return vacationRequestRepository.findByEmpAuthorEmpId(empID);
    }

    // I am finding those request that overlap with each other.
    @Override
    public List<VacationRequest> GetOverlappingRequests() {
        List<VacationRequest> allRequests = vacationRequestRepository.findAll();
        Set<VacationRequest> overlappingRequests = new HashSet<>();

        // I am Comparing each request with every other request to find overlaps
        for (int i = 0; i < allRequests.size(); i++) {
            VacationRequest VacReq1 = allRequests.get(i);

            for (int j = i + 1; j < allRequests.size(); j++) {
                VacationRequest VacReq2 = allRequests.get(j);

                // I am checking if the two requests overlap in their date range.
                boolean overlap = !VacReq1.getVacEndDate().isBefore(VacReq2.getVacStartDate()) &&
                        !VacReq1.getVacStartDate().isAfter(VacReq2.getVacEndDate());

                if (overlap) {
                    // Add both requests to the set if they overlap (avoids duplicates)
                    overlappingRequests.add(VacReq1);
                    overlappingRequests.add(VacReq2);
                }
            }
        }
        // Convert the set to a list before returning
        return new java.util.ArrayList<>(overlappingRequests);
    }

    // This method allows managers to approve or reject a request.
    @Override
    public VacationRequest UpdateRequestStatus(Long requestID, boolean approve, Employee manager) {
        VacationRequest request = vacationRequestRepository.findById(requestID).orElse(null);
        if (request == null) {
            throw new IllegalArgumentException("Request not Found!");
        }

        String role = manager.getEmp_role();

        // This code allow managers only to process those requests
        if (role == null || !role.equalsIgnoreCase("manager")) {
            throw new IllegalArgumentException("Only managers can process requests.");
        }

        /*
         * This part of the code explains if the manageer approves the vacation holidays
         * by taking the subtraction days from employees
         * and providing those remaing holidays for the employees.
         */
        if (approve) {
            request.setVacStatus(VacationRequestStatus.APPROVED);
            Employee author = request.getEmpAuthor();

            int days = (int) (request.getVacEndDate().toEpochDay() - request.getVacStartDate().toEpochDay()) + 1;

            author.setEmp_remaining_vac_days(author.getEmp_remaining_vac_days() - days);
            employeeRepository.save(author);

        } else {
            // if there are not holidays left for employees then reject.
            request.setVacStatus(VacationRequestStatus.REJECTED);

        }
        // This is where I am allowing managers who processed the request.
        request.setEmpResolvedBy(manager);
        return vacationRequestRepository.save(request);

    }

}
