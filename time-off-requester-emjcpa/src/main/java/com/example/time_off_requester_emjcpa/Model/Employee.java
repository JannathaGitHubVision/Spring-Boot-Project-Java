package com.example.time_off_requester_emjcpa.Model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;
import lombok.NoArgsConstructor;

// Here I created an entity for employee using Entity Annotations 
@Entity
@Data // this is a specicial feature which It allows to create getters and setters methods 
@NoArgsConstructor // this allows to have no special constructor on that.
public class Employee {
    @Id
    @GeneratedValue(strategy =  GenerationType.IDENTITY)
    private Long empId;
    private String emp_name;
    private Integer emp_remaining_vac_days = 30;
    private String emp_role;

    
}
