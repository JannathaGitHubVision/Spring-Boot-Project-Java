package com.example.time_off_requester_emjcpa.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.time_off_requester_emjcpa.Model.VacationRequest;
import com.example.time_off_requester_emjcpa.Model.VacationRequestStatus;

// this is a repository interface for VacationRequest Entity
public interface VacationRequestRepository extends JpaRepository<VacationRequest, Long> {
    // Basically here I am finding all vacation request by EmployeeID
    List<VacationRequest> findByEmpAuthorEmpId(Long empId);

    // Find vacation requested by employee ID and vacation status
    List<VacationRequest> findByEmpAuthorEmpIdAndVacStatus(Long empId, VacationRequestStatus vacStatus);

    // Find vacation requests by vacation status
    List<VacationRequest> findByVacStatus(VacationRequestStatus vacStatus);

}
