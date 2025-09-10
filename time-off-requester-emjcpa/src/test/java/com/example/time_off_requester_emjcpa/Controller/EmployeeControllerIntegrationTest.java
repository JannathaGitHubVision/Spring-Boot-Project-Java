package com.example.time_off_requester_emjcpa.Controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.example.time_off_requester_emjcpa.Dto.LeaveRequestDTO;

// Integration tests for EmployeeController REST endpoints

import com.example.time_off_requester_emjcpa.Model.Employee;
import com.example.time_off_requester_emjcpa.Model.VacationRequestStatus;
import com.example.time_off_requester_emjcpa.repository.EmployeeRepository;
import com.example.time_off_requester_emjcpa.repository.VacationRequestRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class EmployeeControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private VacationRequestRepository vacationRequestRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Employee employee;

    // Setup a fresh employee before each test
    @BeforeEach
    void setup() {
        vacationRequestRepository.deleteAll();
        employeeRepository.deleteAll();
        employee = new Employee();
        employee.setEmp_name("Test User");
        employee.setEmp_role("employee");
        employee.setEmp_remaining_vac_days(30);
        employee = employeeRepository.save(employee);
    }

    // Test: Create vacation request with valid dates
    @Test
    void testCreateVacationRequest_Valid() throws Exception {
        LeaveRequestDTO dto = new LeaveRequestDTO();
        dto.setStartDate(LocalDate.now().plusDays(1).toString());
        dto.setEndDate(LocalDate.now().plusDays(3).toString());

        mockMvc.perform(post("/employees/" + employee.getEmpId() + "/requests")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.author").value(employee.getEmpId()))
            .andExpect(jsonPath("$.status").value("PENDING"));
    }

    // Test: Create vacation request with invalid date order
    @Test
    void testCreateVacationRequest_InvalidDates() throws Exception {
        LeaveRequestDTO dto = new LeaveRequestDTO();
        dto.setStartDate(LocalDate.now().plusDays(5).toString());
        dto.setEndDate(LocalDate.now().plusDays(1).toString());

        mockMvc.perform(post("/employees/" + employee.getEmpId() + "/requests")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isBadRequest())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Start date must be before end date")));
    }

    // Test: Create vacation request with missing required fields
    @Test
    void testCreateVacationRequest_MissingFields() throws Exception {
        // Missing endDate
        String json = "{\"startDate\":\"2024-07-10\"}";
        mockMvc.perform(post("/employees/" + employee.getEmpId() + "/requests")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("end_date")));
    }

    // Test: Create vacation request with invalid date format
    @Test
    void testCreateVacationRequest_InvalidDateFormat() throws Exception {
        // Invalid date format
        String json = "{\"startDate\":\"10-07-2024\",\"endDate\":\"12-07-2024\"}";
        mockMvc.perform(post("/employees/" + employee.getEmpId() + "/requests")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("start_date")));
    }

    // Test: Create vacation request exceeding available vacation days
    @Test
    void testCreateVacationRequest_ExceedingVacationDays() throws Exception {
        employee.setEmp_remaining_vac_days(2);
        employeeRepository.save(employee);

        LeaveRequestDTO dto = new LeaveRequestDTO();
        dto.setStartDate(LocalDate.now().plusDays(1).toString());
        dto.setEndDate(LocalDate.now().plusDays(5).toString());

        mockMvc.perform(post("/employees/" + employee.getEmpId() + "/requests")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isBadRequest())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("not many vacation days left")));
    }

    // Test: Get remaining vacation days for employee
    @Test
    void testGetRemainingVacationDays() throws Exception {
        mockMvc.perform(get("/employees/" + employee.getEmpId() + "/remaining-days"))
            .andExpect(status().isOk())
            .andExpect(content().string("30"));
    }

    // Test: Get employee's vacation requests filtered by status
    @Test
    void testGetEmployeeResults() throws Exception {
        mockMvc.perform(get("/employees/" + employee.getEmpId() + "/request")
                .param("status", VacationRequestStatus.PENDING.name()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }
}