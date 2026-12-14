package com.govcon.marketintel.entities.offices.model;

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
@Table(name = "offices")
@Getter
public class Office extends AccountScopedEntity {

    @Column(name = "office_name")
    private String officeName;

    @Column(name = "acronym")
    private String acronym;

    @Column(name = "agency_level")
    private Integer agencyLevel;

    @Column(name = "parent_agency_id")
    private Long parentAgencyId;

    @Column(name = "parent_agency_name")
    private String parentAgencyName;

    @Column(name = "top_level_agency_name")
    private String topLevelAgencyName;

    @Column(name = "cgac")
    private String cgac;
}
