package com.govcon.marketintel.spendinsights.awards.dto;

import com.govcon.marketintel.spendinsights.awards.model.Award;
import com.govcon.marketintel.shared.response.Delimited;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Flat DTO: related records are exposed as xxxId + xxxName pairs for frontend navigation. */
public record AwardDto(
        Long id,
        String awardId,
        String contractNumber,
        Long contractId,
        String vehicleKey,
        Long vehicleId,
        BigDecimal totalObligation,
        Long parentRecipientId,
        String parentRecipientName,
        Long recipientId,
        String recipientName,
        Long awardingAgencyId,
        String awardingAgencyName,
        Long fundingAgencyId,
        String fundingAgencyName,
        String awardingOfficeName,
        String fundingOfficeName,
        String naics,
        String psc,
        Integer subawardCount,
        LocalDate dateSigned,
        LocalDate startDate,
        LocalDate endDate,
        String contractTitle) {

    public static AwardDto from(Award e) {
        return new AwardDto(
                e.getId(),
                e.getAwardId(),
                e.getContractNumber(),
                e.getContractId(),
                e.getVehicleKey(),
                e.getVehicleId(),
                e.getTotalObligation(),
                e.getParentRecipientId(),
                e.getParentRecipientName(),
                e.getRecipientId(),
                e.getRecipientName(),
                e.getAwardingAgencyId(),
                e.getAwardingAgencyName(),
                e.getFundingAgencyId(),
                e.getFundingAgencyName(),
                e.getAwardingOfficeName(),
                e.getFundingOfficeName(),
                e.getNaics(),
                e.getPsc(),
                e.getSubawardCount(),
                e.getDateSigned(),
                e.getStartDate(),
                e.getEndDate(),
                e.getContractTitle());
    }
}
