package com.govcon.marketintel.shared.filtering;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Explicit allow-list of filterable/sortable fields for one feature. */
public final class FieldRegistry {

    private final Map<String, FieldDef> fields;

    private FieldRegistry(Map<String, FieldDef> fields) {
        this.fields = fields;
    }

    public static Builder builder() {
        return new Builder();
    }

    public Optional<FieldDef> find(String name) {
        return name == null ? Optional.empty() : Optional.ofNullable(fields.get(name));
    }

    public Collection<FieldDef> all() {
        return fields.values();
    }

    public static final class Builder {
        private final Map<String, FieldDef> map = new LinkedHashMap<>();

        public Builder string(String name) { return add(name, FieldType.STRING); }
        public Builder integer(String name) { return add(name, FieldType.INTEGER); }
        public Builder longValue(String name) { return add(name, FieldType.LONG); }
        public Builder decimal(String name) { return add(name, FieldType.DECIMAL); }
        public Builder date(String name) { return add(name, FieldType.DATE); }
        public Builder dateTime(String name) { return add(name, FieldType.DATETIME); }

        private Builder add(String name, FieldType type) {
            map.put(name, new FieldDef(name, name, type));
            return this;
        }

        public FieldRegistry build() {
            return new FieldRegistry(Collections.unmodifiableMap(map));
        }
    }
}
