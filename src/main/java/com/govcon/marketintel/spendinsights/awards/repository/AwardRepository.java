package com.govcon.marketintel.spendinsights.awards.repository;

import com.govcon.marketintel.spendinsights.awards.model.Award;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AwardRepository extends JpaRepository<Award, Long>, JpaSpecificationExecutor<Award> {
}
