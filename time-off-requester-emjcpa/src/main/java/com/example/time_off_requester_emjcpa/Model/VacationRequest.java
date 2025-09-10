package com.example.time_off_requester_emjcpa.Model;


import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Data;
import lombok.NoArgsConstructor;

// This is an Vacation REquest entity class for employees which I am allowing were an one employee can be a manager.
@Entity
@Data
@NoArgsConstructor
public class VacationRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long vac_id;
    
    // I am defining the many to one relationship for employees to make request for vacation.
    // the reason I created that it allows one employee can have many vacation request feature
    @ManyToOne
    private Employee empAuthor;

    // Here I am linking that enumeration of 'VacationRequestStatus' class to choose status for vacation
    @Enumerated(EnumType.STRING)
    private VacationRequestStatus vacStatus;

    //Many vacation requests can be resolved by one manager (who is also an employee)
    @ManyToOne
    private Employee empResolvedBy;

    private LocalDateTime requestCreateDateTime; // this is for when request was created
    private LocalDate vacStartDate; // when is the start date for requested vacation
    private LocalDate vacEndDate; // when is the end date for requested vacation
}
