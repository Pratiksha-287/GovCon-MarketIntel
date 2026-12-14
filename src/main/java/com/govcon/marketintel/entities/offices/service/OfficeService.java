package com.govcon.marketintel.entities.offices.service;

import com.govcon.marketintel.entities.offices.dto.OfficeDto;
import com.govcon.marketintel.entities.offices.model.Office;
import com.govcon.marketintel.entities.offices.repository.OfficeRepository;
import com.govcon.marketintel.shared.filtering.AccountScopedSearchService;
import com.govcon.marketintel.shared.filtering.FieldRegistry;
import com.govcon.marketintel.shared.account.CurrentAccount;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class OfficeService extends AccountScopedSearchService<Office, OfficeDto> {

    /** Allow-list for filtering AND sorting. Nothing outside this list can reach a query. */
    private static final FieldRegistry FIELDS = FieldRegistry.builder()
            .string("officeName")
            .string("acronym")
            .integer("agencyLevel")
            .longValue("parentAgencyId")
            .string("parentAgencyName")
            .string("topLevelAgencyName")
            .string("cgac")
            .build();

    private static final List<String> KEYWORD_FIELDS = List.of("officeName", "topLevelAgencyName");

    public OfficeService(OfficeRepository repository, CurrentAccount currentAccount) {
        super(repository, currentAccount, FIELDS, KEYWORD_FIELDS, Sort.by(Sort.Order.asc("agencyLevel"), Sort.Order.asc("officeName")), "Office", OfficeDto::from);
    }
}
