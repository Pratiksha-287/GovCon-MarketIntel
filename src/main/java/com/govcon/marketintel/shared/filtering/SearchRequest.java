package com.govcon.marketintel.shared.filtering;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Sort;

/**
 * Common query-string contract shared by all eight list endpoints.
 * Filter clauses are indexed: filters[0].field=...&amp;filters[0].operator=...&amp;filters[0].value=...&amp;filters[0].enabled=true
 */
@Getter
@Setter
public class SearchRequest {

    public static final int MAX_PAGE_SIZE = 100;

    @Size(max = 200)
    @Schema(description = "Keyword search across the feature's keyword fields.", example = "lockheed")
    private String keyword;

    @Schema(description = "Keyword mode: CONTAINS (Contains), STARTS_WITH (Starting), ENDS_WITH (Ending), EXACT (Exact match).",
            defaultValue = "CONTAINS")
    private FilterOperator searchOperator = FilterOperator.CONTAINS;

    @Valid
    @Size(max = 20)
    @Schema(description = "Advanced filter clauses (indexed query parameters).")
    private List<FilterClause> filters = new ArrayList<>();

    @Schema(description = "How enabled clauses are combined.", defaultValue = "AND")
    private FilterCombination filterCombination = FilterCombination.AND;

    @Min(0)
    @Schema(description = "Zero-based page index.", defaultValue = "0")
    private int page = 0;

    @Min(1)
    @Max(MAX_PAGE_SIZE)
    @Schema(description = "Page size (max 100).", defaultValue = "20")
    private int size = 20;

    @Size(max = 100)
    @Schema(description = "Sort field (must be on the feature's allow-list). Omit for the feature's default sort.")
    private String sortBy;

    @Schema(description = "ASC or DESC (default ASC when sortBy is given).")
    private Sort.Direction sortDirection;
}
