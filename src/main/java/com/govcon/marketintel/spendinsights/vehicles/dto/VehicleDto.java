package com.govcon.marketintel.spendinsights.vehicles.dto;

import com.govcon.marketintel.spendinsights.vehicles.model.Vehicle;
import com.govcon.marketintel.shared.response.Delimited;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Flat DTO: related records are exposed as xxxId + xxxName pairs for frontend navigation. */
public record VehicleDto(
        Long id,
        String contractKey,
        String contractTitle,
        BigDecimal totalObligation,
        Long awardingAgencyId,
        String awardingAgencyName,
        Long fundingAgencyId,
        String fundingAgencyName,
        BigDecimal ceilingAmount,
        Integer totalContracts,
        Integer totalAwards,
        LocalDate startDate,
        LocalDate endDate) {

    public static VehicleDto from(Vehicle e) {
        return new VehicleDto(
                e.getId(),
                e.getContractKey(),
                e.getContractTitle(),
                e.getTotalObligation(),
                e.getAwardingAgencyId(),
                e.getAwardingAgencyName(),
                e.getFundingAgencyId(),
                e.getFundingAgencyName(),
                e.getCeilingAmount(),
                e.getTotalContracts(),
                e.getTotalAwards(),
                e.getStartDate(),
                e.getEndDate());
    }
}
