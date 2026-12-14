package com.govcon.marketintel.shared.security;

import com.govcon.marketintel.shared.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/** Writes the standard error JSON for failures that happen before a controller is reached. */
final class SecurityErrorWriter {

    private SecurityErrorWriter() {
    }

    static void write(HttpServletRequest request, HttpServletResponse response, int status, String code, String message)
            throws IOException {
        ErrorResponse e = ErrorResponse.of(status, code, message, request.getRequestURI());
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write("{\"timestamp\":\"" + e.timestamp() + "\",\"status\":" + e.status()
                + ",\"errorCode\":\"" + esc(e.errorCode()) + "\",\"message\":\"" + esc(e.message())
                + "\",\"path\":\"" + esc(e.path()) + "\"}");
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"").replaceAll("[\\r\\n\\t]", " ");
    }
}
