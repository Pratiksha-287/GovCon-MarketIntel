package com.govcon.marketintel.spendinsights.solicitations.model;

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
@Table(name = "solicitations")
@Getter
public class Solicitation extends AccountScopedEntity {

    @Column(name = "solicitation_number")
    private String solicitationNumber;

    @Column(name = "title")
    private String title;

    @Column(name = "top_office_id")
    private Long topOfficeId;

    @Column(name = "top_office_name")
    private String topOfficeName;

    @Column(name = "posted_date")
    private LocalDate postedDate;

    @Column(name = "set_aside")
    private String setAside;

    @Column(name = "solicitation_type")
    private String solicitationType;

    @Column(name = "response_due_date")
    private LocalDateTime responseDueDate;

    @Column(name = "naics")
    private String naics;

    @Column(name = "psc")
    private String psc;

    @Column(name = "department")
    private String department;
}
