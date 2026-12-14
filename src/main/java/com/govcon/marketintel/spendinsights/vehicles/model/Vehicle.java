package com.govcon.marketintel.spendinsights.vehicles.model;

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
@Table(name = "vehicles")
@Getter
public class Vehicle extends AccountScopedEntity {

    @Column(name = "contract_key")
    private String contractKey;

    @Column(name = "contract_title")
    private String contractTitle;

    @Column(name = "total_obligation", precision = 19, scale = 2)
    private BigDecimal totalObligation;

    @Column(name = "awarding_agency_id")
    private Long awardingAgencyId;

    @Column(name = "awarding_agency_name")
    private String awardingAgencyName;

    @Column(name = "funding_agency_id")
    private Long fundingAgencyId;

    @Column(name = "funding_agency_name")
    private String fundingAgencyName;

    @Column(name = "ceiling_amount", precision = 19, scale = 2)
    private BigDecimal ceilingAmount;

    @Column(name = "total_contracts")
    private Integer totalContracts;

    @Column(name = "total_awards")
    private Integer totalAwards;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;
}
