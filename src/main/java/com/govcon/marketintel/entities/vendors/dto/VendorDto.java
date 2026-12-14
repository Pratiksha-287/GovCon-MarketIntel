package com.govcon.marketintel.entities.vendors.dto;

import com.govcon.marketintel.entities.vendors.model.Vendor;
import com.govcon.marketintel.shared.response.Delimited;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Flat DTO: related records are exposed as xxxId + xxxName pairs for frontend navigation. */
public record VendorDto(
        Long id,
        String recipientName,
        Long parentRecipientId,
        String parentRecipientName,
        List<String> businessType,
        String businessTypeCodes,
        List<String> topFivePrimeCustomers,
        List<String> topFiveCmMarkets,
        List<String> topFiveNaics,
        List<String> topFiveContractVehicles,
        BigDecimal totalAwardsValue,
        BigDecimal lastFyAwardsObligation,
        BigDecimal totalSubawardsValue,
        BigDecimal lastFySubawardsObligation,
        String primaryNaics,
        String city) {

    public static VendorDto from(Vendor e) {
        return new VendorDto(
                e.getId(),
                e.getRecipientName(),
                e.getParentRecipientId(),
                e.getParentRecipientName(),
                Delimited.split(e.getBusinessType()),
                e.getBusinessTypeCodes(),
                Delimited.split(e.getTopFivePrimeCustomers()),
                Delimited.split(e.getTopFiveCmMarkets()),
                Delimited.split(e.getTopFiveNaics()),
                Delimited.split(e.getTopFiveContractVehicles()),
                e.getTotalAwardsValue(),
                e.getLastFyAwardsObligation(),
                e.getTotalSubawardsValue(),
                e.getLastFySubawardsObligation(),
                e.getPrimaryNaics(),
                e.getCity());
    }
}
