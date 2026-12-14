package com.govcon.marketintel.shared.response;

public record Pagination(int page, int size, long totalElements, int totalPages) {
}
