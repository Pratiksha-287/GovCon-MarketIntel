package com.govcon.marketintel.entities.agencies.service;

import com.govcon.marketintel.entities.agencies.dto.AgencyDto;
import com.govcon.marketintel.entities.agencies.model.Agency;
import com.govcon.marketintel.entities.agencies.repository.AgencyRepository;
import com.govcon.marketintel.shared.filtering.AccountScopedSearchService;
import com.govcon.marketintel.shared.filtering.FieldRegistry;
import com.govcon.marketintel.shared.account.CurrentAccount;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class AgencyService extends AccountScopedSearchService<Agency, AgencyDto> {

    /** Allow-list for filtering AND sorting. Nothing outside this list can reach a query. */
    private static final FieldRegistry FIELDS = FieldRegistry.builder()
            .string("agencyName")
            .string("acronym")
            .integer("agencyLevel")
            .longValue("parentAgencyId")
            .string("parentAgencyName")
            .string("topLevelAgencyName")
            .string("cgac")
            .string("description")
            .string("location")
            .build();

    private static final List<String> KEYWORD_FIELDS = List.of("agencyName", "topLevelAgencyName");

    public AgencyService(AgencyRepository repository, CurrentAccount currentAccount) {
        super(repository, currentAccount, FIELDS, KEYWORD_FIELDS, Sort.by(Sort.Order.asc("agencyLevel"), Sort.Order.asc("agencyName")), "Agency", AgencyDto::from);
    }
}
