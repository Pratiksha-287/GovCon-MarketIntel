package com.govcon.marketintel.spendinsights.vehicles.service;

import com.govcon.marketintel.spendinsights.vehicles.dto.VehicleDto;
import com.govcon.marketintel.spendinsights.vehicles.model.Vehicle;
import com.govcon.marketintel.spendinsights.vehicles.repository.VehicleRepository;
import com.govcon.marketintel.shared.filtering.AccountScopedSearchService;
import com.govcon.marketintel.shared.filtering.FieldRegistry;
import com.govcon.marketintel.shared.account.CurrentAccount;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class VehicleService extends AccountScopedSearchService<Vehicle, VehicleDto> {

    /** Allow-list for filtering AND sorting. Nothing outside this list can reach a query. */
    private static final FieldRegistry FIELDS = FieldRegistry.builder()
            .string("contractKey")
            .string("contractTitle")
            .decimal("totalObligation")
            .longValue("awardingAgencyId")
            .string("awardingAgencyName")
            .longValue("fundingAgencyId")
            .string("fundingAgencyName")
            .decimal("ceilingAmount")
            .integer("totalContracts")
            .integer("totalAwards")
            .date("startDate")
            .date("endDate")
            .build();

    private static final List<String> KEYWORD_FIELDS = List.of("contractTitle", "fundingAgencyName", "awardingAgencyName");

    public VehicleService(VehicleRepository repository, CurrentAccount currentAccount) {
        super(repository, currentAccount, FIELDS, KEYWORD_FIELDS, Sort.by(Sort.Order.asc("contractKey")), "Vehicle", VehicleDto::from);
    }
}
