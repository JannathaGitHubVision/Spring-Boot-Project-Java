package com.example.time_off_requester_emjcpa.service;

// This class contains unit tests for VacationRequestServiceImpl.
// It checks vacation request creation, validation, and approval logic.

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.example.time_off_requester_emjcpa.Model.Employee;
import com.example.time_off_requester_emjcpa.Model.VacationRequest;
import com.example.time_off_requester_emjcpa.Model.VacationRequestStatus;
import com.example.time_off_requester_emjcpa.repository.EmployeeRepository;
import com.example.time_off_requester_emjcpa.repository.VacationRequestRepository;

public class VacationRequestServiceImplTest {
    @Mock
    private VacationRequestRepository vacationRequestRepository; // Mock for vacation request data

    @Mock
    private EmployeeRepository employeeRepository; // Mock for employee data

    @InjectMocks
    private VacationRequestServiceImpl vacationRequestService; // Service under test

    private Employee employee; // Test employee object

    // Set up a test employee before each test
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        employee = new Employee();
        employee.setEmpId(1L);
        employee.setEmp_name("Eren");
        employee.setEmp_remaining_vac_days(30);
        employee.setEmp_role("employee");
    }

    // Test: Create a vacation request with valid dates (should succeed)
    @Test
    void testCreateRequest_ValidDates_Success() {
        LocalDate start_date = LocalDate.now().plusDays(1);
        LocalDate end_date = start_date.plusDays(4);

        // Mock repository to save the request
        when(vacationRequestRepository.save(any(VacationRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Call service and check results
        VacationRequest vac_request = vacationRequestService.create_request(employee, start_date, end_date);

        assertEquals(VacationRequestStatus.PENDING, vac_request.getVacStatus());
        assertEquals(employee, vac_request.getEmpAuthor());
        assertEquals(start_date, vac_request.getVacStartDate());
        assertEquals(end_date, vac_request.getVacEndDate());
    }

    // Test: Try to create a vacation request where start date is after end date (should fail)
    @Test
    void testCreateRequest_StartAfterEnd() {
        LocalDate start_date = LocalDate.now().plusDays(5);
        LocalDate end_date = LocalDate.now().plusDays(1);

        // Call service and expect an exception
        Exception ex = assertThrows(IllegalArgumentException.class,
                () -> vacationRequestService.create_request(employee, start_date, end_date));
        assertTrue(ex.getMessage().contains("Start date must be before end date"));
    }

    // Test: Try to create a vacation request when employee does not have enough vacation days (should fail)
    @Test
    void testCreateRequest_NotEnoughDays() {
        employee.setEmp_remaining_vac_days(2);
        LocalDate start_date = LocalDate.now().plusDays(1);
        LocalDate end_date = start_date.plusDays(4);

        // Call service and expect an exception
        Exception ex = assertThrows(IllegalArgumentException.class,
                () -> vacationRequestService.create_request(employee, start_date, end_date));
        assertTrue(ex.getMessage().contains("not many vacation days left"));
    }

    // Test: Approve a vacation request as a manager (should succeed)
    @Test
    void testApproveRequest_ManagerRole_Success() {
        Employee manager = new Employee();
        manager.setEmpId(2L);
        manager.setEmp_role("manager");

        VacationRequest vac_request = new VacationRequest();
        vac_request.setVac_id(1L);
        vac_request.setEmpAuthor(employee);
        vac_request.setVacStatus(VacationRequestStatus.PENDING);
        vac_request.setVacStartDate(LocalDate.now().plusDays(1));
        vac_request.setVacEndDate(LocalDate.now().plusDays(3));

        // Mock repository to find and save the request
        when(vacationRequestRepository.findById(1L)).thenReturn(Optional.of(vac_request));
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);
        when(vacationRequestRepository.save(any(VacationRequest.class))).thenReturn(vac_request);

        // Call service and check results
        VacationRequest result = vacationRequestService.approave_request(1L, manager);

        assertEquals(VacationRequestStatus.APPROVED, result.getVacStatus());
        assertEquals(manager, result.getEmpResolvedBy());
    }

    // Test: Try to approve a vacation request as a non-manager (should fail)
    @Test
    void testApproveRequest_NotManager_ThrowsException() {
        Employee notManager = new Employee();
        notManager.setEmpId(2L);
        notManager.setEmp_role("employee");

        VacationRequest request = new VacationRequest();
        request.setVac_id(1L);
        request.setEmpAuthor(employee);
        request.setVacStatus(VacationRequestStatus.PENDING);

        // Mock repository to find the request
        when(vacationRequestRepository.findById(1L)).thenReturn(Optional.of(request));

        // Call service and expect an exception
        Exception ex = assertThrows(IllegalArgumentException.class,
                () -> vacationRequestService.approave_request(1L, notManager));
        assertTrue(ex.getMessage().contains("Only managers can approve request"));
    }
}