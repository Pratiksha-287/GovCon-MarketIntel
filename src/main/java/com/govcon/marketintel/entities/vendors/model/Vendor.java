package com.govcon.marketintel.entities.vendors.model;

import com.govcon.marketintel.shared.persistence.AccountScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Getter;

/** Table and columns are created automatically (ddl-auto=update). Rename via @Table/@Column if needed. */
@Entity
@Table(name = "vendors")
@Getter
public class Vendor extends AccountScopedEntity {

    @Column(name = "recipient_name")
    private String recipientName;

    @Column(name = "parent_recipient_id")
    private Long parentRecipientId;

    @Column(name = "parent_recipient_name")
    private String parentRecipientName;

    @Column(name = "business_type", length = 2000)
    private String businessType;

    @Column(name = "business_type_codes")
    private String businessTypeCodes;

    @Column(name = "top_five_prime_customers", length = 2000)
    private String topFivePrimeCustomers;

    @Column(name = "top_five_cm_markets", length = 2000)
    private String topFiveCmMarkets;

    @Column(name = "top_five_naics", length = 2000)
    private String topFiveNaics;

    @Column(name = "top_five_contract_vehicles", length = 2000)
    private String topFiveContractVehicles;

    @Column(name = "total_awards_value", precision = 19, scale = 2)
    private BigDecimal totalAwardsValue;

    @Column(name = "last_fy_awards_obligation", precision = 19, scale = 2)
    private BigDecimal lastFyAwardsObligation;

    @Column(name = "total_subawards_value", precision = 19, scale = 2)
    private BigDecimal totalSubawardsValue;

    @Column(name = "last_fy_subawards_obligation", precision = 19, scale = 2)
    private BigDecimal lastFySubawardsObligation;

    @Column(name = "primary_naics")
    private String primaryNaics;

    @Column(name = "city")
    private String city;
}
