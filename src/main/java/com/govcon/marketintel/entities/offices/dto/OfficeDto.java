package com.govcon.marketintel.entities.offices.dto;

import com.govcon.marketintel.entities.offices.model.Office;
import com.govcon.marketintel.shared.response.Delimited;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Flat DTO: related records are exposed as xxxId + xxxName pairs for frontend navigation. */
public record OfficeDto(
        Long id,
        String officeName,
        String acronym,
        Integer agencyLevel,
        Long parentAgencyId,
        String parentAgencyName,
        String topLevelAgencyName,
        String cgac) {

    public static OfficeDto from(Office e) {
        return new OfficeDto(
                e.getId(),
                e.getOfficeName(),
                e.getAcronym(),
                e.getAgencyLevel(),
                e.getParentAgencyId(),
                e.getParentAgencyName(),
                e.getTopLevelAgencyName(),
                e.getCgac());
    }
}
