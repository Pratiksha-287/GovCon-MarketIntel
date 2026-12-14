package com.govcon.marketintel.shared.response;

/** Standard envelope for single-record responses. */
public record ApiResponse<T>(T data, String message) {
    public static <T> ApiResponse<T> of(T data, String message) {
        return new ApiResponse<>(data, message);
    }
}
