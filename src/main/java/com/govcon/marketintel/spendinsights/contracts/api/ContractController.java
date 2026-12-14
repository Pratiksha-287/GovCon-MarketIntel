package com.govcon.marketintel.spendinsights.contracts.api;

import com.govcon.marketintel.spendinsights.contracts.dto.ContractDto;
import com.govcon.marketintel.spendinsights.contracts.service.ContractService;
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
@RequestMapping("/api/spend-insights/contracts")
@Tag(name = "Contracts")
public class ContractController {

    private final ContractService service;

    public ContractController(ContractService service) {
        this.service = service;
    }

    @Operation(summary = "List Contracts",
            description = "Keyword search, advanced filters (AND/OR, enable/disable), pagination and sorting. Keyword fields: vehicleKey, contractNumber, recipientName, parentRecipientName, awardingAgencyName, fundingAgencyName, contractTitle. Filter and sort fields: contractNumber, contractTitle, vehicleKey, vehicleId, totalObligation, recipientId, recipientName, parentRecipientId, parentRecipientName, awardingAgencyId, awardingAgencyName, fundingAgencyId, fundingAgencyName, naics, psc, dateSigned, startDate, endDate, solicitationNumber, solicitationId.")
    @GetMapping
    public PagedResponse<ContractDto> list(@ParameterObject @Valid SearchRequest request) {
        return PagedResponse.of(service.search(request), "Records fetched successfully");
    }

    @Operation(summary = "Get a Contract by id",
            description = "Returns 404 when the record does not exist or belongs to another account.")
    @GetMapping("/{id}")
    public ApiResponse<ContractDto> get(@PathVariable Long id) {
        return ApiResponse.of(service.get(id), "Record fetched successfully");
    }
}
