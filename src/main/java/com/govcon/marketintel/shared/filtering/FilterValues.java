package com.govcon.marketintel.shared.filtering;

import com.govcon.marketintel.shared.exception.InvalidFilterException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/** Type-aware conversion of raw filter text; no framework dependencies. */
public final class FilterValues {

    private FilterValues() {
    }

    public static Object parse(FieldDef field, String raw) {
        String v = raw.trim();
        try {
            return switch (field.type()) {
                case STRING -> v;
                case INTEGER -> Integer.valueOf(v);
                case LONG -> Long.valueOf(v);
                case DECIMAL -> new BigDecimal(v);
                case DATE -> LocalDate.parse(v);
                case DATETIME -> v.contains("T") ? LocalDateTime.parse(v) : LocalDate.parse(v).atStartOfDay();
            };
        } catch (NumberFormatException | DateTimeParseException e) {
            throw new InvalidFilterException("Invalid value for field '" + field.name() + "'; expected " + field.type());
        }
    }

    public static List<Object> parseList(FieldDef field, String raw) {
        List<Object> out = new ArrayList<>();
        for (String part : raw.split(",")) {
            if (!part.isBlank()) {
                out.add(parse(field, part));
            }
        }
        if (out.isEmpty()) {
            throw new InvalidFilterException("At least one value is required for IN on field '" + field.name() + "'");
        }
        return out;
    }

    /** Escapes LIKE wildcards so user text is always treated literally (pair with escape char '\'). */
    public static String escapeLike(String s) {
        return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
