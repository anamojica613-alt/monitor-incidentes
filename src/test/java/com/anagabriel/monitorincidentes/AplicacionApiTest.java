package com.anagabriel.monitorincidentes;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Sin @WithMockUser a nivel de clase: cada prueba fija su propio rol, como en PermisosApiTest.
@SpringBootTest
@AutoConfigureMockMvc
class AplicacionApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private AplicacionRepository aplicaciones;

    @Autowired
    private IncidenteRepository incidentes;

    @Autowired
    private ServidorRepository servidores;

    @Autowired
    private ClienteRepository clientes;

    @Autowired
    private UsuarioRepository usuarios;

    @Autowired
    private HistorialIncidenteRepository historiales;

    @Autowired
    private PasswordEncoder codificador;

    private long servidorId;
    private long otroServidorId;
    private long tecnicoId;
    private long consultaId;

    @BeforeEach
    void preparar() {
        historiales.deleteAll();
        incidentes.deleteAll();
        aplicaciones.deleteAll();
        servidores.deleteAll();
        clientes.deleteAll();
        usuarios.deleteAll();

        Cliente cliente = new Cliente();
        cliente.setNombre("Cliente Aplicaciones");
        Cliente clienteGuardado = clientes.save(cliente);

        Servidor servidor = new Servidor();
        servidor.setNombre("srv-aplicaciones-01");
        servidor.setCliente(clienteGuardado);
        servidorId = servidores.save(servidor).getId();

        Servidor otroServidor = new Servidor();
        otroServidor.setNombre("srv-aplicaciones-02");
        otroServidor.setCliente(clienteGuardado);
        otroServidorId = servidores.save(otroServidor).getId();

        tecnicoId = crearUsuario("tecnico-apps", Rol.TECNICO);
        consultaId = crearUsuario("consulta-apps", Rol.CONSULTA);
    }

    @AfterEach
    void limpiarDespues() {
        historiales.deleteAll();
        incidentes.deleteAll();
        aplicaciones.deleteAll();
        servidores.deleteAll();
        clientes.deleteAll();
        usuarios.deleteAll();
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void creaUnaAplicacionParaUnServidorYResponsableExistentes() throws Exception {
        crear("Portal de pagos", servidorId, tecnicoId)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Portal de pagos"))
                .andExpect(jsonPath("$.servidorId").value(servidorId))
                .andExpect(jsonPath("$.servidorNombre").value("srv-aplicaciones-01"))
                .andExpect(jsonPath("$.responsableId").value(tecnicoId))
                .andExpect(jsonPath("$.responsableNombre").value("tecnico-apps"));
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void noCreaConServidorInexistente() throws Exception {
        crear("App huerfana", 999999L, tecnicoId).andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void noCreaConResponsableInexistente() throws Exception {
        crear("App sin responsable", servidorId, 999999L).andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void noCreaConResponsableDeRolConsulta() throws Exception {
        crear("App con responsable de consulta", servidorId, consultaId).andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void noRepiteNombreEnElMismoServidor() throws Exception {
        crear("Portal de pagos", servidorId, tecnicoId).andExpect(status().isCreated());
        crear("PORTAL DE PAGOS", servidorId, tecnicoId).andExpect(status().isConflict());
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void elMismoNombreSiSeRepiteEnOtroServidor() throws Exception {
        crear("Portal de pagos", servidorId, tecnicoId).andExpect(status().isCreated());
        crear("Portal de pagos", otroServidorId, tecnicoId).andExpect(status().isCreated());
    }

    @Test
    @WithMockUser(roles = "TECNICO")
    void tecnicoNoRegistraAplicaciones() throws Exception {
        long antes = aplicaciones.count();
        crear("Intento de técnico", servidorId, tecnicoId).andExpect(status().isForbidden());
        assertEquals(antes, aplicaciones.count());
    }

    @Test
    @WithMockUser(roles = "CONSULTA")
    void consultaNoRegistraAplicacionesPeroSiLasVe() throws Exception {
        long antes = aplicaciones.count();
        crear("Intento de consulta", servidorId, tecnicoId).andExpect(status().isForbidden());
        assertEquals(antes, aplicaciones.count());

        mvc.perform(get("/aplicaciones")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void listaLasAplicacionesOrdenadasPorNombre() throws Exception {
        crear("Zeta", servidorId, tecnicoId).andExpect(status().isCreated());
        crear("Alfa", servidorId, tecnicoId).andExpect(status().isCreated());

        mvc.perform(get("/aplicaciones"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Alfa"))
                .andExpect(jsonPath("$[1].nombre").value("Zeta"));
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void unIncidenteConAplicacionDelMismoServidorLaIncluye() throws Exception {
        long aplicacionId = crearAplicacionYObtenerId("Portal de pagos", servidorId, tecnicoId);

        mvc.perform(post("/incidentes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo": "Portal caido", "servidorId": %d, "aplicacionId": %d}
                                """.formatted(servidorId, aplicacionId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.aplicacionId").value(aplicacionId));
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void unIncidenteConAplicacionDeOtroServidorDa400() throws Exception {
        long aplicacionId = crearAplicacionYObtenerId("Portal de pagos", otroServidorId, tecnicoId);

        long antes = incidentes.count();
        mvc.perform(post("/incidentes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo": "Portal caido", "servidorId": %d, "aplicacionId": %d}
                                """.formatted(servidorId, aplicacionId)))
                .andExpect(status().isBadRequest());
        assertEquals(antes, incidentes.count());
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void unIncidenteConAplicacionInexistenteDa400() throws Exception {
        mvc.perform(post("/incidentes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo": "Portal caido", "servidorId": %d, "aplicacionId": 999999}
                                """.formatted(servidorId)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void unIncidenteSinAplicacionFuncionaComoAntes() throws Exception {
        mvc.perform(post("/incidentes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo": "Disco lleno", "servidorId": %d}
                                """.formatted(servidorId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.aplicacionId").isEmpty());
    }

    private long crearUsuario(String nombreUsuario, Rol rol) {
        Usuario usuario = new Usuario();
        usuario.setNombreUsuario(nombreUsuario);
        usuario.setContrasenaHash(codificador.encode("clave1234"));
        usuario.setRol(rol);
        return usuarios.save(usuario).getId();
    }

    private ResultActions crear(String nombre, long servidorId, long responsableId) throws Exception {
        return mvc.perform(post("/aplicaciones")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nombre": "%s", "servidorId": %d, "responsableId": %d}
                        """.formatted(nombre, servidorId, responsableId)));
    }

    private long crearAplicacionYObtenerId(String nombre, long servidorId, long responsableId) throws Exception {
        String respuesta = crear(nombre, servidorId, responsableId).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.<Number>read(respuesta, "$.id").longValue();
    }
}
