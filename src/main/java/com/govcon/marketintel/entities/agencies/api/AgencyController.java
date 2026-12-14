package com.govcon.marketintel.entities.agencies.api;

import com.govcon.marketintel.entities.agencies.dto.AgencyDto;
import com.govcon.marketintel.entities.agencies.service.AgencyService;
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
@RequestMapping("/api/entities/agencies")
@Tag(name = "Agencies")
public class AgencyController {

    private final AgencyService service;

    public AgencyController(AgencyService service) {
        this.service = service;
    }

    @Operation(summary = "List Agencies",
            description = "Keyword search, advanced filters (AND/OR, enable/disable), pagination and sorting. Keyword fields: agencyName, topLevelAgencyName. Filter and sort fields: agencyName, acronym, agencyLevel, parentAgencyId, parentAgencyName, topLevelAgencyName, cgac, description, location.")
    @GetMapping
    public PagedResponse<AgencyDto> list(@ParameterObject @Valid SearchRequest request) {
        return PagedResponse.of(service.search(request), "Records fetched successfully");
    }

    @Operation(summary = "Get a Agency by id",
            description = "Returns 404 when the record does not exist or belongs to another account.")
    @GetMapping("/{id}")
    public ApiResponse<AgencyDto> get(@PathVariable Long id) {
        return ApiResponse.of(service.get(id), "Record fetched successfully");
    }
}
