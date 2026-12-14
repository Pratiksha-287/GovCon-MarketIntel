package com.govcon.marketintel.spendinsights.solicitations.dto;

import com.govcon.marketintel.spendinsights.solicitations.model.Solicitation;
import com.govcon.marketintel.shared.response.Delimited;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Flat DTO: related records are exposed as xxxId + xxxName pairs for frontend navigation. */
public record SolicitationDto(
        Long id,
        String solicitationNumber,
        String title,
        Long topOfficeId,
        String topOfficeName,
        LocalDate postedDate,
        String setAside,
        String solicitationType,
        LocalDateTime responseDueDate,
        String naics,
        String psc,
        String department) {

    public static SolicitationDto from(Solicitation e) {
        return new SolicitationDto(
                e.getId(),
                e.getSolicitationNumber(),
                e.getTitle(),
                e.getTopOfficeId(),
                e.getTopOfficeName(),
                e.getPostedDate(),
                e.getSetAside(),
                e.getSolicitationType(),
                e.getResponseDueDate(),
                e.getNaics(),
                e.getPsc(),
                e.getDepartment());
    }
}
