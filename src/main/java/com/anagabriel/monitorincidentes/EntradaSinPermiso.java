package com.anagabriel.monitorincidentes;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;

// Hay sesión (el token es válido) pero el rol no alcanza para esta ruta. Se
// registra igual que EntradaSinSesion, en exceptionHandling y en
// oauth2ResourceServer, para que el formato del 403 sea el mismo en ambos casos.
public class EntradaSinPermiso implements AccessDeniedHandler {

    private final JsonMapper jsonMapper;

    public EntradaSinPermiso(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                        AccessDeniedException accessDeniedException) throws IOException {
        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setContentType("application/problem+json");
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN,
                "No tiene permiso para esta acción");
        response.getWriter().write(jsonMapper.writeValueAsString(problema));
    }
}
