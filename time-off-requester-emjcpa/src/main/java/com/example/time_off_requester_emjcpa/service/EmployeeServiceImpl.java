package com.example.time_off_requester_emjcpa.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.time_off_requester_emjcpa.Model.Employee;
import com.example.time_off_requester_emjcpa.Model.VacationRequest;
import com.example.time_off_requester_emjcpa.Model.VacationRequestStatus;
import com.example.time_off_requester_emjcpa.repository.EmployeeRepository;
import com.example.time_off_requester_emjcpa.repository.VacationRequestRepository;

// This class is all about providing services feature that is related to employees
@Service
public class EmployeeServiceImpl implements EmployeeService {

    // here I am access employee database using repository
    @Autowired
    private EmployeeRepository employeeRepository;

     //here I am accesing vacation request database using repository
    @Autowired
    private VacationRequestRepository vacationReqRepository;

    /* 
     * Here this method getting all the vacation request that is made by employee
     * and providign an option filtered them by status.
     */
    @Override
    public List<VacationRequest> getEmployeeRequests(Long empID, Optional<VacationRequestStatus> status) {
        if (status.isPresent()) {
            // If a status is provided, return requests with that status
            return vacationReqRepository.findByEmpAuthorEmpIdAndVacStatus(empID, status.get());
        } else {
            // If no status is provided, return all requests for the employee
            return vacationReqRepository.findByEmpAuthorEmpId(empID);
        }
    }

   
     /* Here I am getting remaining vacation days from a specific employee */
    @Override
    public Integer getRemainingVacationDays (Long empID){
        Employee employee = employeeRepository.findById(empID).orElse(null) ;
        if (employee == null) {
            throw new IllegalArgumentException("Employee Not found");
        }

        // Return the number of vacation days left
        return employee.getEmp_remaining_vac_days();
    }

     // Here i am getting employee information using employee ID
        public Employee getEmployee(Long empID) {
        Employee employee = employeeRepository.findById(empID).orElse(null);
        if (employee == null) {
            throw new IllegalArgumentException("Employee not found");
        }
        // Return the employee object
        return employee;
    }

    
}
