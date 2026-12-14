package com.govcon.marketintel.spendinsights.solicitations.service;

import com.govcon.marketintel.spendinsights.solicitations.dto.SolicitationDto;
import com.govcon.marketintel.spendinsights.solicitations.model.Solicitation;
import com.govcon.marketintel.spendinsights.solicitations.repository.SolicitationRepository;
import com.govcon.marketintel.shared.filtering.AccountScopedSearchService;
import com.govcon.marketintel.shared.filtering.FieldRegistry;
import com.govcon.marketintel.shared.account.CurrentAccount;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class SolicitationService extends AccountScopedSearchService<Solicitation, SolicitationDto> {

    /** Allow-list for filtering AND sorting. Nothing outside this list can reach a query. */
    private static final FieldRegistry FIELDS = FieldRegistry.builder()
            .string("solicitationNumber")
            .string("title")
            .longValue("topOfficeId")
            .string("topOfficeName")
            .date("postedDate")
            .string("setAside")
            .string("solicitationType")
            .dateTime("responseDueDate")
            .string("naics")
            .string("psc")
            .string("department")
            .build();

    private static final List<String> KEYWORD_FIELDS = List.of("title", "solicitationNumber");

    public SolicitationService(SolicitationRepository repository, CurrentAccount currentAccount) {
        super(repository, currentAccount, FIELDS, KEYWORD_FIELDS, Sort.by(Sort.Order.desc("responseDueDate")), "Solicitation", SolicitationDto::from);
    }
}
