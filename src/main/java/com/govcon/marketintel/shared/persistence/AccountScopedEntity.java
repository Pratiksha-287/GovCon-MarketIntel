package com.govcon.marketintel.shared.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;

/** Base for every table that is isolated per account. */
@MappedSuperclass
@Getter
public abstract class AccountScopedEntity {

    /** JPA attribute name used by the shared account restriction. */
    public static final String ACCOUNT_ATTRIBUTE = "accountExternalReferenceCode";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "account_external_reference_code", length = 100)
    private String accountExternalReferenceCode;
}
