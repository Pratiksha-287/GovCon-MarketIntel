package com.govcon.marketintel.entities.agencies.dto;

import com.govcon.marketintel.entities.agencies.model.Agency;
import com.govcon.marketintel.shared.response.Delimited;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Flat DTO: related records are exposed as xxxId + xxxName pairs for frontend navigation. */
public record AgencyDto(
        Long id,
        String agencyName,
        String acronym,
        Integer agencyLevel,
        Long parentAgencyId,
        String parentAgencyName,
        String topLevelAgencyName,
        String cgac,
        String description,
        String location) {

    public static AgencyDto from(Agency e) {
        return new AgencyDto(
                e.getId(),
                e.getAgencyName(),
                e.getAcronym(),
                e.getAgencyLevel(),
                e.getParentAgencyId(),
                e.getParentAgencyName(),
                e.getTopLevelAgencyName(),
                e.getCgac(),
                e.getDescription(),
                e.getLocation());
    }
}
