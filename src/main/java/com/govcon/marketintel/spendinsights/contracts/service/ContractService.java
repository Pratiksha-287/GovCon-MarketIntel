package com.govcon.marketintel.spendinsights.contracts.service;

import com.govcon.marketintel.spendinsights.contracts.dto.ContractDto;
import com.govcon.marketintel.spendinsights.contracts.model.Contract;
import com.govcon.marketintel.spendinsights.contracts.repository.ContractRepository;
import com.govcon.marketintel.shared.filtering.AccountScopedSearchService;
import com.govcon.marketintel.shared.filtering.FieldRegistry;
import com.govcon.marketintel.shared.account.CurrentAccount;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class ContractService extends AccountScopedSearchService<Contract, ContractDto> {

    /** Allow-list for filtering AND sorting. Nothing outside this list can reach a query. */
    private static final FieldRegistry FIELDS = FieldRegistry.builder()
            .string("contractNumber")
            .string("contractTitle")
            .string("vehicleKey")
            .longValue("vehicleId")
            .decimal("totalObligation")
            .longValue("recipientId")
            .string("recipientName")
            .longValue("parentRecipientId")
            .string("parentRecipientName")
            .longValue("awardingAgencyId")
            .string("awardingAgencyName")
            .longValue("fundingAgencyId")
            .string("fundingAgencyName")
            .string("naics")
            .string("psc")
            .date("dateSigned")
            .date("startDate")
            .date("endDate")
            .string("solicitationNumber")
            .longValue("solicitationId")
            .build();

    private static final List<String> KEYWORD_FIELDS = List.of("vehicleKey", "contractNumber", "recipientName", "parentRecipientName", "awardingAgencyName", "fundingAgencyName", "contractTitle");

    public ContractService(ContractRepository repository, CurrentAccount currentAccount) {
        super(repository, currentAccount, FIELDS, KEYWORD_FIELDS, Sort.by(Sort.Order.desc("totalObligation")), "Contract", ContractDto::from);
    }
}
