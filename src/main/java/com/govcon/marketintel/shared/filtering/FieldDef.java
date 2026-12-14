package com.govcon.marketintel.shared.filtering;

/** One allow-listed field: public API name, JPA attribute path and data type. */
public record FieldDef(String name, String path, FieldType type) {
}
