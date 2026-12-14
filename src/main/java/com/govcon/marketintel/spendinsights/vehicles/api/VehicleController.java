package com.govcon.marketintel.spendinsights.vehicles.api;

import com.govcon.marketintel.spendinsights.vehicles.dto.VehicleDto;
import com.govcon.marketintel.spendinsights.vehicles.service.VehicleService;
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
@RequestMapping("/api/spend-insights/vehicles")
@Tag(name = "Vehicles")
public class VehicleController {

    private final VehicleService service;

    public VehicleController(VehicleService service) {
        this.service = service;
    }

    @Operation(summary = "List Vehicles",
            description = "Keyword search, advanced filters (AND/OR, enable/disable), pagination and sorting. Keyword fields: contractTitle, fundingAgencyName, awardingAgencyName. Filter and sort fields: contractKey, contractTitle, totalObligation, awardingAgencyId, awardingAgencyName, fundingAgencyId, fundingAgencyName, ceilingAmount, totalContracts, totalAwards, startDate, endDate.")
    @GetMapping
    public PagedResponse<VehicleDto> list(@ParameterObject @Valid SearchRequest request) {
        return PagedResponse.of(service.search(request), "Records fetched successfully");
    }

    @Operation(summary = "Get a Vehicle by id",
            description = "Returns 404 when the record does not exist or belongs to another account.")
    @GetMapping("/{id}")
    public ApiResponse<VehicleDto> get(@PathVariable Long id) {
        return ApiResponse.of(service.get(id), "Record fetched successfully");
    }
}
