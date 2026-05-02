package com.hugo.security.jwt.security.handler;

import java.io.IOException;
import java.time.Instant;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public final class SecurityErrorResponse {

    private SecurityErrorResponse() {
    }

    public static void write(
            HttpServletRequest request,
            HttpServletResponse response,
            int status,
            String title,
            String detail
    ) throws IOException {
        response.setStatus(status);
        response.setContentType("application/problem+json");
        response.setCharacterEncoding("UTF-8");

        String body = """
                {"detail":"%s","instance":"%s","status":%d,"title":"%s","timestamp":"%s"}\
                """.formatted(
                escape(detail),
                escape(request.getRequestURI()),
                status,
                escape(title),
                Instant.now()
        );

        response.getWriter().write(body);
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }

        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }
}
