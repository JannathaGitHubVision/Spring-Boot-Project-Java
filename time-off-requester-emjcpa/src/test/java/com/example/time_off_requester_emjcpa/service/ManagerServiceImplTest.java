package com.example.time_off_requester_emjcpa.service;

// This class contains unit tests for the ManagerServiceImpl class.
// It checks manager actions like approving/rejecting vacation requests and filtering requests by status.

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Optional;
import java.util.List;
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

public class ManagerServiceImplTest {
    @Mock
    private VacationRequestRepository vacationRequestRepository; // Mock for vacation request data

    @Mock
    private EmployeeRepository employeeRepository; // Mock for employee data

    @InjectMocks
    private ManagerServiceImpl managerServiceImpl; // Service under test

    private Employee manager; // Test manager object
    private Employee employee; // Test employee object

    // Set up test manager and employee before each test
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        manager = new Employee();
        manager.setEmpId(1L);
        manager.setEmp_name("Manager");
        manager.setEmp_role("manager");

        employee = new Employee();
        employee.setEmpId(2L);
        employee.setEmp_name("Employee");
        employee.setEmp_role("employee");
        employee.setEmp_remaining_vac_days(10);
    }

    // Test: Approve a vacation request as a manager (should succeed)
    @Test
    void testUpdateRequestStatus_Approve_Success() {
        VacationRequest request = new VacationRequest();
        request.setVac_id(100L);
        request.setEmpAuthor(employee);
        request.setVacStatus(VacationRequestStatus.PENDING);
        request.setVacStartDate(LocalDate.now().plusDays(1));
        request.setVacEndDate(LocalDate.now().plusDays(3));

        // Mock repository to return the request and save changes
        when(vacationRequestRepository.findById(100L)).thenReturn(Optional.of(request));
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);
        when(vacationRequestRepository.save(any(VacationRequest.class))).thenReturn(request);

        // Call service and check results
        VacationRequest result = managerServiceImpl.UpdateRequestStatus(100L, true, manager);

        assertEquals(VacationRequestStatus.APPROVED, result.getVacStatus());
        assertEquals(manager, result.getEmpResolvedBy());
    }

    // Test: Try to approve a request as a non-manager (should throw exception)
    @Test
    void testUpdateRequestStatus_Approve_NotManager_ThrowsException() {
        VacationRequest request = new VacationRequest();
        request.setVac_id(101L);
        request.setEmpAuthor(employee);
        request.setVacStatus(VacationRequestStatus.PENDING);

        // Mock repository to return the request
        when(vacationRequestRepository.findById(101L)).thenReturn(Optional.of(request));

        // Call service and expect an exception
        Exception ex = assertThrows(IllegalArgumentException.class,
                () -> managerServiceImpl.UpdateRequestStatus(101L, true, employee));
        assertTrue(ex.getMessage().contains("Only managers can process requests."));
    }

    // Test: Reject a vacation request as a manager (should succeed)
    @Test
    void testUpdateRequestStatus_Reject_Success() {
        VacationRequest request = new VacationRequest();
        request.setVac_id(102L);
        request.setEmpAuthor(employee);
        request.setVacStatus(VacationRequestStatus.PENDING);

        // Mock repository to return the request and save changes
        when(vacationRequestRepository.findById(102L)).thenReturn(Optional.of(request));
        when(vacationRequestRepository.save(any(VacationRequest.class))).thenReturn(request);

        // Call service and check results
        VacationRequest result = managerServiceImpl.UpdateRequestStatus(102L, false, manager);

        assertEquals(VacationRequestStatus.REJECTED, result.getVacStatus());
        assertEquals(manager, result.getEmpResolvedBy());
    }

    // Test: Try to reject a request as a non-manager (should throw exception)
    @Test
    void testUpdateRequestStatus_Reject_NotManager_ThrowsException() {
        VacationRequest request = new VacationRequest();
        request.setVac_id(103L);
        request.setEmpAuthor(employee);
        request.setVacStatus(VacationRequestStatus.PENDING);

        // Mock repository to return the request
        when(vacationRequestRepository.findById(103L)).thenReturn(Optional.of(request));

        // Call service and expect an exception
        Exception ex = assertThrows(IllegalArgumentException.class,
                () -> managerServiceImpl.UpdateRequestStatus(103L, false, employee));
        assertTrue(ex.getMessage().contains("Only managers can process requests."));
    }

    // Test: Get all vacation requests filtered by status (e.g., PENDING)
    @Test
    void testGetAllRequests_FilterByStatus() {
        VacationRequest req1 = new VacationRequest();
        req1.setVacStatus(VacationRequestStatus.PENDING);
        VacationRequest req2 = new VacationRequest();
        req2.setVacStatus(VacationRequestStatus.PENDING);

        List<VacationRequest> pendingRequests = Arrays.asList(req1, req2);

        // Mock repository to return pending requests
        when(vacationRequestRepository.findByVacStatus(VacationRequestStatus.PENDING))
                .thenReturn(pendingRequests);

        // Call service and check results
        List<VacationRequest> result = managerServiceImpl.GetAllRequests(Optional.of(VacationRequestStatus.PENDING));

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(r -> r.getVacStatus() == VacationRequestStatus.PENDING));
    }
}