package com.trustanddonate.backend.mvp_v1.security;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class ApiAuthErrorHandler {

    public static void write(
            HttpServletResponse response,
            int status,
            String error,
            String message
    ) throws IOException {

        response.setStatus(status);
        response.setContentType("application/json");

        response.getWriter().write(
            String.format("""
                {
                  "error": "%s",
                  "message": "%s"
                }
            """, error, message)
        );
    }
}
