package fr._42.transcendence.tournamentservice.config;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

final class AuthErrors {
    private AuthErrors() {}

    static void unauthorized(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(
                "{\"error\": \"INVALID_CREDENTIALS\", \"message\": \"Token is invalid or has expired.\"}");
    }

    static void forbidden(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(
                "{\"error\": \"FORBIDDEN\", \"message\": \"You do not have permission for this operation.\"}");
    }
}