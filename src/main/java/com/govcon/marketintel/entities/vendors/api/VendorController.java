package com.govcon.marketintel.entities.vendors.api;

import com.govcon.marketintel.entities.vendors.dto.VendorDto;
import com.govcon.marketintel.entities.vendors.service.VendorService;
import com.govcon.marketintel.shared.filtering.SearchRequest;
import com.govcon.marketintel.shared.response.ApiResponse;
import com.govcon.marketintel.shared.response.PagedResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/entities/vendors")
@Tag(name = "Vendors")
public class VendorController {

    private final VendorService service;

    public VendorController(VendorService service) {
        this.service = service;
    }

    @Operation(summary = "List Vendors",
            description = "Keyword search, advanced filters (AND/OR, enable/disable), pagination and sorting. Keyword fields: recipientName, businessTypeCodes, parentRecipientName, city. Filter and sort fields: recipientName, parentRecipientId, parentRecipientName, businessType, businessTypeCodes, topFivePrimeCustomers, topFiveCmMarkets, topFiveNaics, topFiveContractVehicles, totalAwardsValue, lastFyAwardsObligation, totalSubawardsValue, lastFySubawardsObligation, primaryNaics, city.")
    @GetMapping
    public PagedResponse<VendorDto> list(@ParameterObject @Valid SearchRequest request) {
        return PagedResponse.of(service.search(request), "Records fetched successfully");
    }

    @Operation(summary = "Get a Vendor by id",
            description = "Returns 404 when the record does not exist or belongs to another account.")
    @GetMapping("/{id}")
    public ApiResponse<VendorDto> get(@PathVariable Long id) {
        return ApiResponse.of(service.get(id), "Record fetched successfully");
    }
}
