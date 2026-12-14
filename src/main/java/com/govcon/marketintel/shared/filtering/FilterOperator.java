package com.govcon.marketintel.shared.filtering;

public enum FilterOperator {
    CONTAINS, STARTS_WITH, ENDS_WITH, EXACT, EQUALS, NOT_EQUALS,
    GREATER_THAN, LESS_THAN, GREATER_THAN_OR_EQUAL, LESS_THAN_OR_EQUAL,
    IN, IS_NULL, IS_NOT_NULL;

    public boolean takesValue() {
        return this != IS_NULL && this != IS_NOT_NULL;
    }

    /** The four modes offered by the keyword drop-down: Starting, Ending, Contains, Exact match. */
    public boolean isKeywordOperator() {
        return this == CONTAINS || this == STARTS_WITH || this == ENDS_WITH || this == EXACT;
    }
}
