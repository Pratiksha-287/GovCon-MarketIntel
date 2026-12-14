package com.govcon.marketintel.shared.filtering;

import java.util.EnumSet;
import java.util.Set;

import static com.govcon.marketintel.shared.filtering.FilterOperator.*;

/** Column data types and the operators each one supports. */
public enum FieldType {
    STRING(EnumSet.of(CONTAINS, STARTS_WITH, ENDS_WITH, EXACT, EQUALS, NOT_EQUALS, IN, IS_NULL, IS_NOT_NULL)),
    INTEGER(ordered()),
    LONG(ordered()),
    DECIMAL(ordered()),
    DATE(ordered()),
    DATETIME(ordered());

    private final Set<FilterOperator> operators;

    FieldType(Set<FilterOperator> operators) {
        this.operators = operators;
    }

    private static Set<FilterOperator> ordered() {
        return EnumSet.of(EQUALS, NOT_EQUALS, GREATER_THAN, LESS_THAN, GREATER_THAN_OR_EQUAL,
                LESS_THAN_OR_EQUAL, IN, IS_NULL, IS_NOT_NULL);
    }

    public boolean allows(FilterOperator operator) {
        return operators.contains(operator);
    }

    public Set<FilterOperator> operators() {
        return operators;
    }
}
