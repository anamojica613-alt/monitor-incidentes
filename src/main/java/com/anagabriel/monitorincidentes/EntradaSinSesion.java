package com.anagabriel.monitorincidentes;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;

// Se usa para los dos casos de 401: sin token (exceptionHandling) y con un token
// no válido (oauth2ResourceServer), así el formato es el mismo en ambos.
public class EntradaSinSesion implements AuthenticationEntryPoint {

    private final JsonMapper jsonMapper;

    public EntradaSinSesion(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                          AuthenticationException authException) throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType("application/problem+json");
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED,
                "Falta iniciar sesión o el token no es válido");
        response.getWriter().write(jsonMapper.writeValueAsString(problema));
    }
}
