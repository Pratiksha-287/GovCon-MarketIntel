package com.govcon.marketintel.shared.response;

import java.util.List;
import org.springframework.data.domain.Page;

/** Standard envelope for list responses. */
public record PagedResponse<T>(List<T> data, Pagination pagination, String message) {
    public static <T> PagedResponse<T> of(Page<T> page, String message) {
        return new PagedResponse<>(
                page.getContent(),
                new Pagination(page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages()),
                message);
    }
}
