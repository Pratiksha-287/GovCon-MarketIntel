package com.govcon.marketintel.entities.offices.api;

import com.govcon.marketintel.entities.offices.dto.OfficeDto;
import com.govcon.marketintel.entities.offices.service.OfficeService;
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
@RequestMapping("/api/entities/offices")
@Tag(name = "Offices")
public class OfficeController {

    private final OfficeService service;

    public OfficeController(OfficeService service) {
        this.service = service;
    }

    @Operation(summary = "List Offices",
            description = "Keyword search, advanced filters (AND/OR, enable/disable), pagination and sorting. Keyword fields: officeName, topLevelAgencyName. Filter and sort fields: officeName, acronym, agencyLevel, parentAgencyId, parentAgencyName, topLevelAgencyName, cgac.")
    @GetMapping
    public PagedResponse<OfficeDto> list(@ParameterObject @Valid SearchRequest request) {
        return PagedResponse.of(service.search(request), "Records fetched successfully");
    }

    @Operation(summary = "Get a Office by id",
            description = "Returns 404 when the record does not exist or belongs to another account.")
    @GetMapping("/{id}")
    public ApiResponse<OfficeDto> get(@PathVariable Long id) {
        return ApiResponse.of(service.get(id), "Record fetched successfully");
    }
}
