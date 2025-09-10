package com.example.time_off_requester_emjcpa.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.time_off_requester_emjcpa.Model.Employee;


// This is a Repository interface for Employee entity
// this allows to extends the JpaRepository to provide CRUD operations for Employee
public interface EmployeeRepository extends JpaRepository<Employee,Long> {

    
}
