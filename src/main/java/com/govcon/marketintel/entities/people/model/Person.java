package com.govcon.marketintel.entities.people.model;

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
@Table(name = "people")
@Getter
public class Person extends AccountScopedEntity {

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "job_title")
    private String jobTitle;

    @Column(name = "email")
    private String email;

    @Column(name = "phone")
    private String phone;

    @Column(name = "office_id")
    private Long officeId;

    @Column(name = "office_name")
    private String officeName;

    @Column(name = "agency_id")
    private Long agencyId;

    @Column(name = "agency_name")
    private String agencyName;

    @Column(name = "city")
    private String city;

    @Column(name = "state")
    private String state;
}
