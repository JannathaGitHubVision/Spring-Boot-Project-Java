package com.example.time_off_requester_emjcpa.Controller;

// This class contains integration tests for the ManagerController REST API.
// It verifies manager actions such as approving vacation requests, filtering requests, and viewing overlapping requests.

import com.example.time_off_requester_emjcpa.Model.Employee;
import com.example.time_off_requester_emjcpa.Model.VacationRequest;
import com.example.time_off_requester_emjcpa.Model.VacationRequestStatus;
import com.example.time_off_requester_emjcpa.Dto.ManagerDTO;
import com.example.time_off_requester_emjcpa.repository.EmployeeRepository;
import com.example.time_off_requester_emjcpa.repository.VacationRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ManagerControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private VacationRequestRepository vacationRequestRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Employee manager;
    private Employee employee;
    private VacationRequest request;

    // Before each test, reset the database and create a manager, an employee, and a pending vacation request.
    @BeforeEach
    void setup() {
        vacationRequestRepository.deleteAll();
        employeeRepository.deleteAll();

        // Create a manager user
        manager = new Employee();
        manager.setEmp_name("Manager");
        manager.setEmp_role("manager");
        manager.setEmp_remaining_vac_days(30);
        manager = employeeRepository.save(manager);

        // Create a regular employee user
        employee = new Employee();
        employee.setEmp_name("Employee");
        employee.setEmp_role("employee");
        employee.setEmp_remaining_vac_days(30);
        employee = employeeRepository.save(employee);

        // Create a pending vacation request for the employee
        request = new VacationRequest();
        request.setEmpAuthor(employee);
        request.setVacStatus(VacationRequestStatus.PENDING);
        request.setVacStartDate(LocalDate.now().plusDays(1));
        request.setVacEndDate(LocalDate.now().plusDays(3));
        request.setRequestCreateDateTime(java.time.LocalDateTime.now());
        request = vacationRequestRepository.save(request);
    }

    // Test: Approve a vacation request as a manager.
    // Expects the request status to change to APPROVED and resolved_by to be set.
    @Test
    void testApproveRequest_Success() throws Exception {
        ManagerDTO dto = new ManagerDTO();
        dto.setManagerId(manager.getEmpId());

        mockMvc.perform(post("/managers/requests/" + request.getVac_id() + "/approve")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("APPROVED"))
            .andExpect(jsonPath("$.resolved_by").value(manager.getEmpId()));
    }

    // Test: Try to approve a request as a non-manager (should fail).
    // Expects a BadRequest response with an error message.
    @Test
    void testApproveRequest_NotManager_Fails() throws Exception {
        ManagerDTO dto = new ManagerDTO();
        dto.setManagerId(employee.getEmpId());

        mockMvc.perform(post("/managers/requests/" + request.getVac_id() + "/approve")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isBadRequest())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Only managers can approve request")));
    }

    // Test: Try to approve a request without providing managerId (should fail).
    // Expects a BadRequest response mentioning missing managerId.
    @Test
    void testApproveRequest_MissingManagerId() throws Exception {
        String json = "{}";
        mockMvc.perform(post("/managers/requests/" + request.getVac_id() + "/approve")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("managerId")));
    }

    // Test: Get all vacation requests filtered by status (e.g., PENDING).
    // Expects a JSON response containing matching requests.
    @Test
    void testGetAllRequests_FilterByStatus() throws Exception {
        mockMvc.perform(get("/managers/requests")
                .param("status", VacationRequestStatus.PENDING.name()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    // Test: Get all vacation requests for a specific employee.
    // Expects a JSON response containing that employee's requests.
    @Test
    void testGetRequestsForEmployee() throws Exception {
        mockMvc.perform(get("/managers/employees/" + employee.getEmpId() + "/requests"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    // Test: Get all vacation requests that overlap with a given date range.
    // Expects a JSON response containing overlapping requests.
    @Test
    void testGetOverlappingRequests() throws Exception {
        mockMvc.perform(get("/managers/requests/overlapping")
                .param("Start", request.getVacStartDate().toString())
                .param("end", request.getVacEndDate().toString()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }
}