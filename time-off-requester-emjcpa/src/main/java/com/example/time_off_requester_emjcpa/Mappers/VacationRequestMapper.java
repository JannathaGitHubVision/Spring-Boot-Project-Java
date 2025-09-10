package com.example.time_off_requester_emjcpa.Mappers;

import com.example.time_off_requester_emjcpa.Dto.VacationRequestDTO;
import com.example.time_off_requester_emjcpa.Model.VacationRequest;

// This class is used to convert VacationRequest entity objects to VacationRequestDTO objects.
// The purpose is to separate the internal data model from the data sent to the client or between layers.
public class VacationRequestMapper {

    // It Converts a VacationRequest entity to a VacationRequestDTO.
    // This method copies relevant fields from the entity to the DTO.
    public static VacationRequestDTO ToRequestDTO(VacationRequest entity) {
        VacationRequestDTO Dto = new VacationRequestDTO();
        Dto.setID(entity.getVac_id());
        Dto.setAuthor(entity.getEmpAuthor().getEmpId());
        Dto.setStatus(entity.getVacStatus().name());
        Dto.setRequest_created_at(entity.getRequestCreateDateTime().toString());
        Dto.setVac_start_date(entity.getVacStartDate().toString());
        Dto.setVac_end_date(entity.getVacEndDate().toString());
        Dto.setResolved_by(
                entity.getEmpResolvedBy() != null ? entity.getEmpResolvedBy().getEmpId() : null);
        return Dto;
    }

}
