package com.govcon.marketintel.spendinsights.contracts.dto;

import com.govcon.marketintel.spendinsights.contracts.model.Contract;
import com.govcon.marketintel.shared.response.Delimited;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Flat DTO: related records are exposed as xxxId + xxxName pairs for frontend navigation. */
public record ContractDto(
        Long id,
        String contractNumber,
        String contractTitle,
        String vehicleKey,
        Long vehicleId,
        BigDecimal totalObligation,
        Long recipientId,
        String recipientName,
        Long parentRecipientId,
        String parentRecipientName,
        Long awardingAgencyId,
        String awardingAgencyName,
        Long fundingAgencyId,
        String fundingAgencyName,
        String naics,
        String psc,
        LocalDate dateSigned,
        LocalDate startDate,
        LocalDate endDate,
        String solicitationNumber,
        Long solicitationId) {

    public static ContractDto from(Contract e) {
        return new ContractDto(
                e.getId(),
                e.getContractNumber(),
                e.getContractTitle(),
                e.getVehicleKey(),
                e.getVehicleId(),
                e.getTotalObligation(),
                e.getRecipientId(),
                e.getRecipientName(),
                e.getParentRecipientId(),
                e.getParentRecipientName(),
                e.getAwardingAgencyId(),
                e.getAwardingAgencyName(),
                e.getFundingAgencyId(),
                e.getFundingAgencyName(),
                e.getNaics(),
                e.getPsc(),
                e.getDateSigned(),
                e.getStartDate(),
                e.getEndDate(),
                e.getSolicitationNumber(),
                e.getSolicitationId());
    }
}
