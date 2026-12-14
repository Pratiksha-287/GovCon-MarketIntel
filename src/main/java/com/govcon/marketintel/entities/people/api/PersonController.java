package com.govcon.marketintel.entities.people.api;

import com.govcon.marketintel.entities.people.dto.PersonDto;
import com.govcon.marketintel.entities.people.service.PersonService;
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
@RequestMapping("/api/entities/people")
@Tag(name = "People")
public class PersonController {

    private final PersonService service;

    public PersonController(PersonService service) {
        this.service = service;
    }

    @Operation(summary = "List People",
            description = "Keyword search, advanced filters (AND/OR, enable/disable), pagination and sorting. Keyword fields: firstName, lastName, email, jobTitle, officeName, agencyName. Filter and sort fields: firstName, lastName, jobTitle, email, phone, officeId, officeName, agencyId, agencyName, city, state.")
    @GetMapping
    public PagedResponse<PersonDto> list(@ParameterObject @Valid SearchRequest request) {
        return PagedResponse.of(service.search(request), "Records fetched successfully");
    }

    @Operation(summary = "Get a Person by id",
            description = "Returns 404 when the record does not exist or belongs to another account.")
    @GetMapping("/{id}")
    public ApiResponse<PersonDto> get(@PathVariable Long id) {
        return ApiResponse.of(service.get(id), "Record fetched successfully");
    }
}
