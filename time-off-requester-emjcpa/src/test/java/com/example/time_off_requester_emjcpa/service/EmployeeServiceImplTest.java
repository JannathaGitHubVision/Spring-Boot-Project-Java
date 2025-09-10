package com.example.time_off_requester_emjcpa.service;

// Unit tests for EmployeeServiceImpl

import com.example.time_off_requester_emjcpa.Model.Employee;
import com.example.time_off_requester_emjcpa.Model.VacationRequest;
import com.example.time_off_requester_emjcpa.Model.VacationRequestStatus;
import com.example.time_off_requester_emjcpa.repository.EmployeeRepository;
import com.example.time_off_requester_emjcpa.repository.VacationRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository; // Mock for employee data access

    @Mock
    private VacationRequestRepository vacationRequestRepository; // Mock for vacation request data access

    @InjectMocks
    private EmployeeServiceImpl employeeService; // Service under test

    private Employee employee; // Test employee object

    // Set up mocks and a sample employee before each test
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        employee = new Employee();
        employee.setEmpId(1L);
        employee.setEmp_name("Test Employee");
        employee.setEmp_remaining_vac_days(15);
        employee.setEmp_role("employee");
    }

    // Test: Get employee's vacation requests filtered by status
    @Test
    void testGetEmployeeRequests_WithStatus() {
        VacationRequest req1 = new VacationRequest();
        req1.setVacStatus(VacationRequestStatus.APPROVED);
        List<VacationRequest> requests = Collections.singletonList(req1);

        // Mock repository to return approved requests for employee ID 1
        when(vacationRequestRepository.findByEmpAuthorEmpIdAndVacStatus(1L, VacationRequestStatus.APPROVED))
            .thenReturn(requests);

        // Call service and check results
        List<VacationRequest> result = employeeService.getEmployeeRequests(1L, Optional.of(VacationRequestStatus.APPROVED));
        assertEquals(1, result.size());
        assertEquals(VacationRequestStatus.APPROVED, result.get(0).getVacStatus());
    }

    // Test: Get all vacation requests for employee (no status filter)
    @Test
    void testGetEmployeeRequests_WithoutStatus() {
        VacationRequest req1 = new VacationRequest();
        req1.setVacStatus(VacationRequestStatus.PENDING);
        VacationRequest req2 = new VacationRequest();
        req2.setVacStatus(VacationRequestStatus.REJECTED);
        List<VacationRequest> requests = Arrays.asList(req1, req2);

        // Mock repository to return all requests for employee ID 1
        when(vacationRequestRepository.findByEmpAuthorEmpId(1L)).thenReturn(requests);

        // Call service and check results
        List<VacationRequest> result = employeeService.getEmployeeRequests(1L, Optional.empty());
        assertEquals(2, result.size());
    }

    // Test: Get remaining vacation days for employee (success case)
    @Test
    void testGetRemainingVacationDays_Success() {
        // Mock repository to return employee for ID 1
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        Integer days = employeeService.getRemainingVacationDays(1L);
        assertEquals(15, days);
    }

    // Test: Get remaining vacation days for non-existent employee (should throw exception)
    @Test
    void testGetRemainingVacationDays_EmployeeNotFound() {
        // Mock repository to return empty for ID 2
        when(employeeRepository.findById(2L)).thenReturn(Optional.empty());
        Exception ex = assertThrows(IllegalArgumentException.class, () ->
            employeeService.getRemainingVacationDays(2L)
        );
        assertTrue(ex.getMessage().contains("Employee Not found"));
    }

    // Test: Get employee details (success case)
    @Test
    void testGetEmployee_Success() {
        // Mock repository to return employee for ID 1
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        Employee result = employeeService.getEmployee(1L);
        assertEquals(employee, result);
    }

    // Test: Get employee details for non-existent employee (should throw exception)
    @Test
    void testGetEmployee_NotFound() {
        // Mock repository to return empty for ID 2
        when(employeeRepository.findById(2L)).thenReturn(Optional.empty());
        Exception ex = assertThrows(IllegalArgumentException.class, () ->
            employeeService.getEmployee(2L)
        );
        assertTrue(ex.getMessage().contains("Employee not found"));
    }
}