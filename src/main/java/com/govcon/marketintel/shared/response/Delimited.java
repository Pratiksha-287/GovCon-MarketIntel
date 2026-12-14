package com.govcon.marketintel.shared.response;

import java.util.Arrays;
import java.util.List;

/** Helper for multi-valued text columns stored as "a|b|c". */
public final class Delimited {
    private Delimited() {
    }

    public static List<String> split(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        return Arrays.stream(value.split("\\|")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }
}
