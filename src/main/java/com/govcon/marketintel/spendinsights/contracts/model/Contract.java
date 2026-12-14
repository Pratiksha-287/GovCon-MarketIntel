package com.govcon.marketintel.spendinsights.contracts.model;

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
@Table(name = "contracts")
@Getter
public class Contract extends AccountScopedEntity {

    @Column(name = "contract_number")
    private String contractNumber;

    @Column(name = "contract_title")
    private String contractTitle;

    @Column(name = "vehicle_key")
    private String vehicleKey;

    @Column(name = "vehicle_id")
    private Long vehicleId;

    @Column(name = "total_obligation", precision = 19, scale = 2)
    private BigDecimal totalObligation;

    @Column(name = "recipient_id")
    private Long recipientId;

    @Column(name = "recipient_name")
    private String recipientName;

    @Column(name = "parent_recipient_id")
    private Long parentRecipientId;

    @Column(name = "parent_recipient_name")
    private String parentRecipientName;

    @Column(name = "awarding_agency_id")
    private Long awardingAgencyId;

    @Column(name = "awarding_agency_name")
    private String awardingAgencyName;

    @Column(name = "funding_agency_id")
    private Long fundingAgencyId;

    @Column(name = "funding_agency_name")
    private String fundingAgencyName;

    @Column(name = "naics")
    private String naics;

    @Column(name = "psc")
    private String psc;

    @Column(name = "date_signed")
    private LocalDate dateSigned;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "solicitation_number")
    private String solicitationNumber;

    @Column(name = "solicitation_id")
    private Long solicitationId;
}
