package com.anagabriel.monitorincidentes;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Sin @WithMockUser a nivel de clase: cada prueba fija su propio rol, porque
// lo que se prueba aquí es el permiso, no solo que haya sesión.
@SpringBootTest
@AutoConfigureMockMvc
class PermisosApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ClienteRepository clientes;

    @Autowired
    private ServidorRepository servidores;

    @Autowired
    private IncidenteRepository incidentes;

    @Autowired
    private HistorialIncidenteRepository historiales;

    @Autowired
    private UsuarioRepository usuarios;

    @Autowired
    private JwtEncoder jwtEncoder;

    private long clienteId;
    private long servidorId;

    @BeforeEach
    void preparar() {
        historiales.deleteAll();
        incidentes.deleteAll();
        servidores.deleteAll();
        clientes.deleteAll();

        Cliente cliente = new Cliente();
        cliente.setNombre("Cliente Permisos");
        Cliente clienteGuardado = clientes.save(cliente);
        clienteId = clienteGuardado.getId();

        Servidor servidor = new Servidor();
        servidor.setNombre("srv-permisos-01");
        servidor.setCliente(clienteGuardado);
        servidorId = servidores.save(servidor).getId();
    }

    @AfterEach
    void limpiarDespues() {
        historiales.deleteAll();
        incidentes.deleteAll();
        servidores.deleteAll();
        clientes.deleteAll();
    }

    @Test
    @WithMockUser(roles = "CONSULTA")
    void consultaLeeIncidentesPeroNoPuedeCrearUno() throws Exception {
        mvc.perform(get("/incidentes")).andExpect(status().isOk());

        long antes = incidentes.count();
        mvc.perform(post("/incidentes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo": "Intento de consulta", "servidorId": %d}
                                """.formatted(servidorId)))
                .andExpect(status().isForbidden());
        assertEquals(antes, incidentes.count());
    }

    @Test
    @WithMockUser(roles = "CONSULTA")
    void consultaNoVeLosUsuarios() throws Exception {
        mvc.perform(get("/usuarios")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "TECNICO")
    void tecnicoSiVeLosUsuarios() throws Exception {
        // Para poder elegir a quien asignar un incidente, pero sigue sin poder crearlos.
        mvc.perform(get("/usuarios")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "TECNICO")
    void tecnicoCreaIncidentesPeroNoClientesNiServidoresNiUsuarios() throws Exception {
        mvc.perform(post("/incidentes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo": "Incidente de técnico", "servidorId": %d}
                                """.formatted(servidorId)))
                .andExpect(status().isCreated());

        long clientesAntes = clientes.count();
        mvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre": "Cliente de técnico"}
                                """))
                .andExpect(status().isForbidden());
        assertEquals(clientesAntes, clientes.count());

        long servidoresAntes = servidores.count();
        mvc.perform(post("/servidores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre": "srv-de-tecnico", "clienteId": %d}
                                """.formatted(clienteId)))
                .andExpect(status().isForbidden());
        assertEquals(servidoresAntes, servidores.count());

        long usuariosAntes = usuarios.count();
        mvc.perform(post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombreUsuario": "intento-tecnico", "contrasena": "clave1234", "rol": "TECNICO"}
                                """))
                .andExpect(status().isForbidden());
        assertEquals(usuariosAntes, usuarios.count());
    }

    // @WithMockUser arma la sesión simulada directamente con la autoridad que se
    // le pida, sin pasar por el token ni por el convertidor. Esta prueba usa un
    // token real, igual que lo recibiría el cliente, para comprobar que el
    // convertidor de verdad convierte el claim "rol" en la autoridad correcta.
    @Test
    void tokenRealDeUnTecnicoRespetaLosMismosPermisos() throws Exception {
        String token = tokenPara(Rol.TECNICO);

        mvc.perform(get("/incidentes").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mvc.perform(post("/clientes")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre": "Cliente con token real"}
                                """))
                .andExpect(status().isForbidden());
    }

    private String tokenPara(Rol rol) {
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject("prueba-" + rol.name().toLowerCase())
                .claim("rol", rol.name())
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();
        JwsHeader encabezado = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(encabezado, claims)).getTokenValue();
    }
}
