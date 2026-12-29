package com.anagabriel.monitorincidentes;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Sin @WithMockUser a nivel de clase: la prueba de "sin token" necesita una
// petición sin sesión, igual que en PermisosApiTest.
@SpringBootTest
@AutoConfigureMockMvc
class InformeApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private IncidenteRepository incidentes;

    @Autowired
    private ServidorRepository servidores;

    @Autowired
    private ClienteRepository clientes;

    @Autowired
    private HistorialIncidenteRepository historiales;

    private long servidorId;

    @BeforeEach
    void preparar() {
        historiales.deleteAll();
        incidentes.deleteAll();
        servidores.deleteAll();
        clientes.deleteAll();

        Cliente cliente = new Cliente();
        cliente.setNombre("Cliente Informes");
        Cliente clienteGuardado = clientes.save(cliente);

        Servidor servidor = new Servidor();
        servidor.setNombre("srv-informes-01");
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
    @WithMockUser(roles = "ADMINISTRADOR")
    void sinIncidentesTodosLosConteosQuedanEnCero() throws Exception {
        mvc.perform(get("/informes/resumen"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(0))
                .andExpect(jsonPath("$.porEstado.ABIERTO").value(0))
                .andExpect(jsonPath("$.porEstado.ASIGNADO").value(0))
                .andExpect(jsonPath("$.porEstado.CERRADO").value(0))
                .andExpect(jsonPath("$.porPrioridad.BAJA").value(0))
                .andExpect(jsonPath("$.porPrioridad.MEDIA").value(0))
                .andExpect(jsonPath("$.porPrioridad.ALTA").value(0))
                .andExpect(jsonPath("$.vencidos").value(0));
    }

    // Un incidente de cada prioridad y estado, más uno vencido, para que total,
    // porEstado, porPrioridad y vencidos se puedan comprobar todos a la vez.
    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void conIncidentesCuentaTotalesPorEstadoPorPrioridadYVencidos() throws Exception {
        crearYObtenerId("Correo caido"); // ALTA, queda ABIERTO

        long asignado = crearYObtenerId("Disco lleno"); // MEDIA
        mvc.perform(put("/incidentes/{id}/asignar", asignado).param("responsable", "Marta"))
                .andExpect(status().isOk());

        long cerrado = crearYObtenerId("Impresora lenta"); // BAJA
        mvc.perform(put("/incidentes/{id}/cerrar", cerrado).param("solucion", "Se reemplazó el cartucho"))
                .andExpect(status().isOk());

        long vencido = crearYObtenerId("Portal caido"); // ALTA, y además vencido
        ponerFechaLimite(vencido, Instant.now().minus(1, ChronoUnit.HOURS));

        mvc.perform(get("/informes/resumen"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(4))
                .andExpect(jsonPath("$.porEstado.ABIERTO").value(2))
                .andExpect(jsonPath("$.porEstado.ASIGNADO").value(1))
                .andExpect(jsonPath("$.porEstado.CERRADO").value(1))
                .andExpect(jsonPath("$.porPrioridad.ALTA").value(2))
                .andExpect(jsonPath("$.porPrioridad.MEDIA").value(1))
                .andExpect(jsonPath("$.porPrioridad.BAJA").value(1))
                .andExpect(jsonPath("$.vencidos").value(1));
    }

    @Test
    @WithMockUser(roles = "CONSULTA")
    void consultaVeElResumen() throws Exception {
        mvc.perform(get("/informes/resumen")).andExpect(status().isOk());
    }

    @Test
    void sinTokenDa401() throws Exception {
        mvc.perform(get("/informes/resumen")).andExpect(status().isUnauthorized());
    }

    private void ponerFechaLimite(long id, Instant fechaLimite) {
        Incidente incidente = incidentes.findById(id).orElseThrow();
        incidente.setFechaLimite(fechaLimite);
        incidentes.save(incidente);
    }

    private ResultActions crear(String titulo) throws Exception {
        return mvc.perform(post("/incidentes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"titulo": "%s", "servidorId": %d}
                        """.formatted(titulo, servidorId)));
    }

    private long crearYObtenerId(String titulo) throws Exception {
        String respuesta = crear(titulo).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.<Number>read(respuesta, "$.id").longValue();
    }
}
