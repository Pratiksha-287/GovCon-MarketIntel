package com.govcon.marketintel.spendinsights.solicitations.repository;

import com.govcon.marketintel.spendinsights.solicitations.model.Solicitation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SolicitationRepository extends JpaRepository<Solicitation, Long>, JpaSpecificationExecutor<Solicitation> {
}
