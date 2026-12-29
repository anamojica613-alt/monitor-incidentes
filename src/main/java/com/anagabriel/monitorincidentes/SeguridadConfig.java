package com.anagabriel.monitorincidentes;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import tools.jackson.databind.json.JsonMapper;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@Configuration
public class SeguridadConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Un solo bean para la clave: así jwt.secret (o ${random.uuid} en pruebas) se lee
    // una sola vez, y el encoder y el decoder firman/validan con la misma clave.
    @Bean
    public SecretKey claveFirma(@Value("${jwt.secret}") String jwtSecret) {
        byte[] bytes = jwtSecret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("jwt.secret (JWT_SECRET) debe tener al menos 32 bytes");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    public JwtEncoder jwtEncoder(SecretKey claveFirma) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(claveFirma));
    }

    @Bean
    public JwtDecoder jwtDecoder(SecretKey claveFirma) {
        return NimbusJwtDecoder.withSecretKey(claveFirma)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }

    // El claim "rol" (un solo valor, p. ej. "TECNICO") pasa a ser la autoridad
    // "ROLE_TECNICO", que es lo que entienden hasRole/hasAnyRole más abajo.
    @Bean
    public JwtAuthenticationConverter convertidorAutenticacion() {
        JwtGrantedAuthoritiesConverter autoridades = new JwtGrantedAuthoritiesConverter();
        autoridades.setAuthorityPrefix("ROLE_");
        autoridades.setAuthoritiesClaimName("rol");
        JwtAuthenticationConverter convertidor = new JwtAuthenticationConverter();
        convertidor.setJwtGrantedAuthoritiesConverter(autoridades);
        return convertidor;
    }

    @Bean
    public SecurityFilterChain filtroSeguridad(HttpSecurity http, JsonMapper jsonMapper,
                                                JwtAuthenticationConverter convertidorAutenticacion) throws Exception {
        EntradaSinSesion entrada = new EntradaSinSesion(jsonMapper);
        EntradaSinPermiso sinPermiso = new EntradaSinPermiso(jsonMapper);
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(peticiones -> peticiones
                        .requestMatchers("/auth/login", "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**")
                        .permitAll()
                        // Página del tablero (Angular) y sus archivos estáticos: sin token, como cualquier
                        // página pública; las llamadas que hace esa página a la API sí piden token aparte.
                        .requestMatchers(HttpMethod.GET, "/", "/index.html", "/favicon.ico", "/*.js", "/*.css",
                                "/login", "/resumen", "/lista", "/incidente/**")
                        .permitAll()
                        // Ver incidentes, historial, clientes, servidores, aplicaciones y el resumen: los tres roles.
                        .requestMatchers(HttpMethod.GET, "/incidentes/**", "/clientes", "/servidores", "/informes/**", "/aplicaciones")
                        .hasAnyRole("ADMINISTRADOR", "TECNICO", "CONSULTA")
                        // Crear, asignar y cerrar incidentes: ADMINISTRADOR y TECNICO.
                        .requestMatchers(HttpMethod.POST, "/incidentes")
                        .hasAnyRole("ADMINISTRADOR", "TECNICO")
                        .requestMatchers(HttpMethod.PUT, "/incidentes/**")
                        .hasAnyRole("ADMINISTRADOR", "TECNICO")
                        // Ver la lista de usuarios: ADMINISTRADOR y TECNICO (para elegir a quien asignar
                        // un incidente). Crear usuarios sigue siendo solo de ADMINISTRADOR (cae en el catch-all).
                        .requestMatchers(HttpMethod.GET, "/usuarios")
                        .hasAnyRole("ADMINISTRADOR", "TECNICO")
                        // Lo que no esté arriba (registrar clientes/servidores, usuarios)
                        // queda solo para ADMINISTRADOR, para que una ruta nueva no nazca abierta.
                        .anyRequest().hasRole("ADMINISTRADOR"))
                // sin token: lo atrapa exceptionHandling; con un token que no pasa la
                // validación, o con sesión pero sin el rol que hace falta: lo atrapa
                // oauth2ResourceServer. Los dos se registran en ambos lados para que
                // el formato de la respuesta sea el mismo en cualquier camino.
                .exceptionHandling(manejo -> manejo
                        .authenticationEntryPoint(entrada)
                        .accessDeniedHandler(sinPermiso))
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(convertidorAutenticacion))
                        .authenticationEntryPoint(entrada)
                        .accessDeniedHandler(sinPermiso));
        return http.build();
    }
}
