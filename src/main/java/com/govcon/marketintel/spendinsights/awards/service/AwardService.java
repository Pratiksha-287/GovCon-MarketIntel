package com.govcon.marketintel.spendinsights.awards.service;

import com.govcon.marketintel.spendinsights.awards.dto.AwardDto;
import com.govcon.marketintel.spendinsights.awards.model.Award;
import com.govcon.marketintel.spendinsights.awards.repository.AwardRepository;
import com.govcon.marketintel.shared.filtering.AccountScopedSearchService;
import com.govcon.marketintel.shared.filtering.FieldRegistry;
import com.govcon.marketintel.shared.account.CurrentAccount;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class AwardService extends AccountScopedSearchService<Award, AwardDto> {

    /** Allow-list for filtering AND sorting. Nothing outside this list can reach a query. */
    private static final FieldRegistry FIELDS = FieldRegistry.builder()
            .string("awardId")
            .string("contractNumber")
            .longValue("contractId")
            .string("vehicleKey")
            .longValue("vehicleId")
            .decimal("totalObligation")
            .longValue("parentRecipientId")
            .string("parentRecipientName")
            .longValue("recipientId")
            .string("recipientName")
            .longValue("awardingAgencyId")
            .string("awardingAgencyName")
            .longValue("fundingAgencyId")
            .string("fundingAgencyName")
            .string("awardingOfficeName")
            .string("fundingOfficeName")
            .string("naics")
            .string("psc")
            .integer("subawardCount")
            .date("dateSigned")
            .date("startDate")
            .date("endDate")
            .string("contractTitle")
            .build();

    private static final List<String> KEYWORD_FIELDS = List.of("vehicleKey", "contractNumber", "awardId", "awardingOfficeName", "fundingOfficeName", "recipientName");

    public AwardService(AwardRepository repository, CurrentAccount currentAccount) {
        super(repository, currentAccount, FIELDS, KEYWORD_FIELDS, Sort.by(Sort.Order.desc("totalObligation")), "Award", AwardDto::from);
    }
}
