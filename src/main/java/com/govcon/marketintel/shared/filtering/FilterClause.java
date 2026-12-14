package com.govcon.marketintel.shared.filtering;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/** One row of the Advanced Filter dialog (Use checkbox, Category, Value). */
@Getter
@Setter
public class FilterClause {

    @NotBlank
    @Size(max = 100)
    @Schema(description = "Filter category (field name). Must be on the feature's allow-list.", example = "recipientName")
    private String field;

    @NotNull
    @Schema(description = "Comparison operator; must be compatible with the field's data type.", example = "CONTAINS")
    private FilterOperator operator;

    @Size(max = 1000)
    @Schema(description = "Value. For IN use a comma-separated list. Dates: yyyy-MM-dd. Omit for IS_NULL / IS_NOT_NULL.",
            example = "lockheed")
    private String value;

    @Schema(description = "The 'Use' checkbox. Disabled clauses are ignored.", example = "true", defaultValue = "true")
    private boolean enabled = true;
}
