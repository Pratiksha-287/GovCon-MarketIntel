package com.govcon.marketintel.entities.vendors.service;

import com.govcon.marketintel.entities.vendors.dto.VendorDto;
import com.govcon.marketintel.entities.vendors.model.Vendor;
import com.govcon.marketintel.entities.vendors.repository.VendorRepository;
import com.govcon.marketintel.shared.filtering.AccountScopedSearchService;
import com.govcon.marketintel.shared.filtering.FieldRegistry;
import com.govcon.marketintel.shared.account.CurrentAccount;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class VendorService extends AccountScopedSearchService<Vendor, VendorDto> {

    /** Allow-list for filtering AND sorting. Nothing outside this list can reach a query. */
    private static final FieldRegistry FIELDS = FieldRegistry.builder()
            .string("recipientName")
            .longValue("parentRecipientId")
            .string("parentRecipientName")
            .string("businessType")
            .string("businessTypeCodes")
            .string("topFivePrimeCustomers")
            .string("topFiveCmMarkets")
            .string("topFiveNaics")
            .string("topFiveContractVehicles")
            .decimal("totalAwardsValue")
            .decimal("lastFyAwardsObligation")
            .decimal("totalSubawardsValue")
            .decimal("lastFySubawardsObligation")
            .string("primaryNaics")
            .string("city")
            .build();

    private static final List<String> KEYWORD_FIELDS = List.of("recipientName", "businessTypeCodes", "parentRecipientName", "city");

    public VendorService(VendorRepository repository, CurrentAccount currentAccount) {
        super(repository, currentAccount, FIELDS, KEYWORD_FIELDS, Sort.by(Sort.Order.asc("recipientName")), "Vendor", VendorDto::from);
    }
}
