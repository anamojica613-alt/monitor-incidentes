package com.anagabriel.monitorincidentes;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Sin @WithMockUser: aquí se prueba la seguridad real (login, token, rutas
// protegidas), no una sesión simulada.
@SpringBootTest
@AutoConfigureMockMvc
class AuthApiTest {

    private static final String NOMBRE_USUARIO = "laura";
    private static final String CONTRASENA = "clave1234";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UsuarioRepository repositorio;

    @Autowired
    private PasswordEncoder codificador;

    @Autowired
    private JwtEncoder jwtEncoder;

    @BeforeEach
    void prepararUsuario() {
        repositorio.deleteAll();
        Usuario usuario = new Usuario();
        usuario.setNombreUsuario(NOMBRE_USUARIO);
        usuario.setContrasenaHash(codificador.encode(CONTRASENA));
        usuario.setRol(Rol.TECNICO);
        repositorio.save(usuario);
    }

    @Test
    void iniciaSesionConMayusculasYEspacios() throws Exception {
        login("""
                {"nombreUsuario": "  LAURA  ", "contrasena": "clave1234"}
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
    }

    @Test
    void rechazaContrasenaMalaYUsuarioInexistenteConElMismoMensaje() throws Exception {
        String respuestaContrasenaMala = login("""
                {"nombreUsuario": "laura", "contrasena": "otraClave"}
                """).andExpect(status().isUnauthorized()).andReturn().getResponse().getContentAsString();

        String respuestaUsuarioInexistente = login("""
                {"nombreUsuario": "noexiste", "contrasena": "clave1234"}
                """).andExpect(status().isUnauthorized()).andReturn().getResponse().getContentAsString();

        String detalleContrasenaMala = JsonPath.read(respuestaContrasenaMala, "$.detail");
        String detalleUsuarioInexistente = JsonPath.read(respuestaUsuarioInexistente, "$.detail");
        assertEquals(detalleContrasenaMala, detalleUsuarioInexistente);
    }

    @Test
    void rechazaNombreOContrasenaEnBlanco() throws Exception {
        login("""
                {"nombreUsuario": " ", "contrasena": "clave1234"}
                """).andExpect(status().isBadRequest());
        login("""
                {"nombreUsuario": "laura", "contrasena": " "}
                """).andExpect(status().isBadRequest());
    }

    @Test
    void rutaProtegidaSinTokenDa401EnProblemDetails() throws Exception {
        mvc.perform(get("/incidentes"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.valueOf("application/problem+json")));
    }

    @Test
    void rutaProtegidaConElTokenDelLoginDa200() throws Exception {
        mvc.perform(get("/incidentes").header("Authorization", "Bearer " + obtenerToken()))
                .andExpect(status().isOk());
    }

    @Test
    void rechazaUnTokenInventado() throws Exception {
        mvc.perform(get("/incidentes").header("Authorization", "Bearer esto-no-es-un-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void creaUnUsuarioSinTokenDa401YNoCambiaElRepositorio() throws Exception {
        long antes = repositorio.count();
        mvc.perform(post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombreUsuario": "nuevo", "contrasena": "clave1234", "rol": "TECNICO"}
                                """))
                .andExpect(status().isUnauthorized());
        assertEquals(antes, repositorio.count());
    }

    @Test
    void swaggerSinTokenDa200() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
    }

    @Test
    void rechazaUnTokenVencido() throws Exception {
        Instant haceDosHoras = Instant.now().minus(2, ChronoUnit.HOURS);
        Instant haceUnaHora = Instant.now().minus(1, ChronoUnit.HOURS);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(NOMBRE_USUARIO)
                .claim("rol", Rol.TECNICO.name())
                .issuedAt(haceDosHoras)
                .expiresAt(haceUnaHora)
                .build();
        JwsHeader encabezado = JwsHeader.with(MacAlgorithm.HS256).build();
        String tokenVencido = jwtEncoder.encode(JwtEncoderParameters.from(encabezado, claims)).getTokenValue();

        mvc.perform(get("/incidentes").header("Authorization", "Bearer " + tokenVencido))
                .andExpect(status().isUnauthorized());
    }

    private ResultActions login(String json) throws Exception {
        return mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private String obtenerToken() throws Exception {
        String respuesta = login("""
                {"nombreUsuario": "laura", "contrasena": "clave1234"}
                """).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(respuesta, "$.token");
    }
}
