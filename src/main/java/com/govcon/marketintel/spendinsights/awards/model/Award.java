package com.govcon.marketintel.spendinsights.awards.model;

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
@Table(name = "awards")
@Getter
public class Award extends AccountScopedEntity {

    @Column(name = "award_id")
    private String awardId;

    @Column(name = "contract_number")
    private String contractNumber;

    @Column(name = "contract_id")
    private Long contractId;

    @Column(name = "vehicle_key")
    private String vehicleKey;

    @Column(name = "vehicle_id")
    private Long vehicleId;

    @Column(name = "total_obligation", precision = 19, scale = 2)
    private BigDecimal totalObligation;

    @Column(name = "parent_recipient_id")
    private Long parentRecipientId;

    @Column(name = "parent_recipient_name")
    private String parentRecipientName;

    @Column(name = "recipient_id")
    private Long recipientId;

    @Column(name = "recipient_name")
    private String recipientName;

    @Column(name = "awarding_agency_id")
    private Long awardingAgencyId;

    @Column(name = "awarding_agency_name")
    private String awardingAgencyName;

    @Column(name = "funding_agency_id")
    private Long fundingAgencyId;

    @Column(name = "funding_agency_name")
    private String fundingAgencyName;

    @Column(name = "awarding_office_name")
    private String awardingOfficeName;

    @Column(name = "funding_office_name")
    private String fundingOfficeName;

    @Column(name = "naics")
    private String naics;

    @Column(name = "psc")
    private String psc;

    @Column(name = "subaward_count")
    private Integer subawardCount;

    @Column(name = "date_signed")
    private LocalDate dateSigned;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "contract_title")
    private String contractTitle;
}
