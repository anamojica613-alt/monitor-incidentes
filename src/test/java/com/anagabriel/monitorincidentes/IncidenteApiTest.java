package com.anagabriel.monitorincidentes;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Prueba de integración: arranca Spring y H2, y llama a las rutas sin abrir un puerto.
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(roles = "ADMINISTRADOR")
class IncidenteApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private IncidenteRepository repositorio;

    @Autowired
    private ServidorRepository servidores;

    @Autowired
    private ClienteRepository clientes;

    @Autowired
    private HistorialIncidenteRepository historiales;

    private long clienteId;
    private long servidorId;

    @BeforeEach
    void preparar() {
        historiales.deleteAll();
        repositorio.deleteAll();
        servidores.deleteAll();
        clientes.deleteAll();

        clienteId = crearCliente("Cliente Prueba");
        servidorId = crearServidor("srv-prueba-01", clienteId);
    }

    @AfterEach
    void limpiarDespues() {
        historiales.deleteAll();
        repositorio.deleteAll();
        servidores.deleteAll();
        clientes.deleteAll();
    }

    // El id del servidor cambia en cada prueba porque @BeforeEach crea uno nuevo;
    // por eso ya no puede ser una constante y el JSON lleva el servidorId adentro.
    private String disco() {
        return """
                {"titulo": "Disco lleno", "servidorId": %d}
                """.formatted(servidorId);
    }

    // DTO

    @Test
    void alCrearIgnoraLosCamposQueControlaElServidor() throws Exception {
        long primero = crearYObtenerId(disco());

        crear("""
                {"id": %d, "titulo": "Otro", "servidorId": %d, "estado": "CERRADO",
                 "responsable": "x", "prioridad": "ALTA", "fechaCierre": "2000-01-01T00:00:00Z"}
                """.formatted(primero, servidorId))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("ABIERTO"))
                .andExpect(jsonPath("$.responsable").isEmpty())
                .andExpect(jsonPath("$.prioridad").value("BAJA"))
                .andExpect(jsonPath("$.fechaCierre").isEmpty());

        assertEquals(2, repositorio.count());
        assertEquals("Disco lleno", repositorio.findById(primero).orElseThrow().getTitulo());
    }

    @Test
    void rechazaUnTituloEnBlanco() throws Exception {
        crear("""
                {"titulo": " ", "servidorId": %d}
                """.formatted(servidorId)).andExpect(status().isBadRequest());
    }

    @Test
    void rechazaUnServidorQueNoExiste() throws Exception {
        crear("""
                {"titulo": "Disco lleno", "servidorId": 999999}
                """).andExpect(status().isBadRequest());
    }

    // Obtener uno

    @Test
    void obtieneUnIncidenteExistente() throws Exception {
        long id = crearYObtenerId(disco());

        mvc.perform(get("/incidentes/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.titulo").value("Disco lleno"));
    }

    @Test
    void devuelveNotFoundSiElIncidenteNoExiste() throws Exception {
        mvc.perform(get("/incidentes/{id}", 999999)).andExpect(status().isNotFound());
    }

    // Observacion (la escribe quien crea el incidente; es opcional a nivel de API)

    @Test
    void guardaLaObservacionSiLaMandan() throws Exception {
        long id = crearYObtenerId("""
                {"titulo": "Disco lleno", "servidorId": %d,
                 "observacion": "El disco esta casi lleno, revisar la particion /var"}
                """.formatted(servidorId));

        mvc.perform(get("/incidentes/{id}", id))
                .andExpect(jsonPath("$.observacion").value("El disco esta casi lleno, revisar la particion /var"));
    }

    @Test
    void laObservacionEsOpcional() throws Exception {
        long id = crearYObtenerId(disco());

        mvc.perform(get("/incidentes/{id}", id)).andExpect(jsonPath("$.observacion").isEmpty());
    }

    // Duplicados

    @Test
    void rechazaUnDuplicadoAunqueCambienMayusculasYEspacios() throws Exception {
        crearYObtenerId(disco());

        crear("""
                {"titulo": "  DISCO LLENO ", "servidorId": %d}
                """.formatted(servidorId)).andExpect(status().isConflict());
    }

    @Test
    void rechazaUnDuplicadoDeUnIncidenteAsignado() throws Exception {
        long id = crearYObtenerId(disco());
        mvc.perform(put("/incidentes/{id}/asignar", id).param("responsable", "Laura"))
                .andExpect(status().isOk());

        crear(disco()).andExpect(status().isConflict());
    }

    @Test
    void permiteElMismoTituloEnUnServidorDelMismoNombreEnOtroCliente() throws Exception {
        crearYObtenerId(disco());

        long otroCliente = crearCliente("Otro Cliente");
        long otroServidor = crearServidor("srv-prueba-01", otroCliente);

        crear("""
                {"titulo": "Disco lleno", "servidorId": %d}
                """.formatted(otroServidor)).andExpect(status().isCreated());
    }

    @Test
    void permiteRepetirCuandoElAnteriorEstaCerrado() throws Exception {
        long id = crearYObtenerId(disco());
        mvc.perform(put("/incidentes/{id}/cerrar", id).param("solucion", "Se reemplazó el disco"))
                .andExpect(status().isOk());

        crear(disco()).andExpect(status().isCreated());
    }

    // Responsable

    @Test
    void rechazaUnResponsableEnBlanco() throws Exception {
        long id = crearYObtenerId(disco());

        mvc.perform(put("/incidentes/{id}/asignar", id).param("responsable", " "))
                .andExpect(status().isBadRequest());

        assertEquals(Estado.ABIERTO, repositorio.findById(id).orElseThrow().getEstado());
    }

    // Solución al cerrar

    @Test
    void rechazaUnaSolucionEnBlancoAlCerrar() throws Exception {
        long id = crearYObtenerId(disco());

        mvc.perform(put("/incidentes/{id}/cerrar", id).param("solucion", " "))
                .andExpect(status().isBadRequest());

        assertEquals(Estado.ABIERTO, repositorio.findById(id).orElseThrow().getEstado());
    }

    @Test
    void rechazaUnaSolucionDeMasDe255Caracteres() throws Exception {
        long id = crearYObtenerId(disco());

        mvc.perform(put("/incidentes/{id}/cerrar", id).param("solucion", "a".repeat(256)))
                .andExpect(status().isBadRequest());

        assertEquals(Estado.ABIERTO, repositorio.findById(id).orElseThrow().getEstado());
    }

    @Test
    void elCierreDejaLaSolucionComoDetalleEnElHistorial() throws Exception {
        long id = crearYObtenerId(disco());

        mvc.perform(put("/incidentes/{id}/cerrar", id).param("solucion", "Se reinició el servicio"))
                .andExpect(status().isOk());

        mvc.perform(get("/incidentes/{id}/historial", id))
                .andExpect(jsonPath("$[1].accion").value("CERRADO"))
                .andExpect(jsonPath("$[1].detalle").value("Se reinició el servicio"));
    }

    // Páginas

    @Test
    void divideLaListaEnPaginas() throws Exception {
        crearYObtenerId(disco());
        long servidor2 = crearServidor("srv-prueba-02", clienteId);
        crearYObtenerId("""
                {"titulo": "Disco lleno", "servidorId": %d}
                """.formatted(servidor2));
        long servidor3 = crearServidor("srv-prueba-03", clienteId);
        long tercero = crearYObtenerId("""
                {"titulo": "Disco lleno", "servidorId": %d}
                """.formatted(servidor3));

        mvc.perform(get("/incidentes").param("pagina", "1").param("tamano", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(tercero))
                .andExpect(header().string("X-Total-Count", "3"));
    }

    @Test
    void rechazaUnaPaginaOUnTamanoFueraDeRango() throws Exception {
        mvc.perform(get("/incidentes").param("pagina", "-1"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/incidentes").param("tamano", "0"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/incidentes").param("tamano", "101"))
                .andExpect(status().isBadRequest());
    }

    // Documentación

    @Test
    void publicaLaDocumentacion() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/incidentes']").exists());
    }

    // Errores

    @Test
    void losErroresExplicanElMotivo() throws Exception {
        mvc.perform(put("/incidentes/{id}/cerrar", 999999).param("solucion", "x"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("No existe"));
    }

    // Fechas

    @Test
    void registraLaFechaDeCreacionYLuegoLaDeCierre() throws Exception {
        crear(disco())
                .andExpect(jsonPath("$.fechaCreacion").isNotEmpty())
                .andExpect(jsonPath("$.fechaCierre").isEmpty());
        long id = repositorio.findAll().getFirst().getId();

        mvc.perform(put("/incidentes/{id}/cerrar", id).param("solucion", "Se liberó espacio en el disco"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fechaCierre").isNotEmpty());
    }

    // Filtro por estado

    @Test
    void filtraPorEstado() throws Exception {
        long cerrado = crearYObtenerId(disco());
        mvc.perform(put("/incidentes/{id}/cerrar", cerrado).param("solucion", "Resuelto"))
                .andExpect(status().isOk());
        long abierto = crearYObtenerId(disco());

        mvc.perform(get("/incidentes").param("estado", "ABIERTO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(abierto));
        mvc.perform(get("/incidentes"))
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void rechazaUnEstadoQueNoExiste() throws Exception {
        mvc.perform(get("/incidentes").param("estado", "PERDIDO"))
                .andExpect(status().isBadRequest());
    }

    // Búsqueda por texto

    @Test
    void buscaEnElTituloYEnElServidorSinImportarMayusculas() throws Exception {
        long disco = crearYObtenerId(disco());
        long servidorCorreo = crearServidor("srv-correo", clienteId);
        long correo = crearYObtenerId("""
                {"titulo": "Correo caido", "servidorId": %d}
                """.formatted(servidorCorreo));

        mvc.perform(get("/incidentes").param("q", "DISCO"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(disco));
        mvc.perform(get("/incidentes").param("q", "srv-CORREO"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(correo));
    }

    @Test
    void combinaLaBusquedaConElEstado() throws Exception {
        long cerrado = crearYObtenerId(disco());
        mvc.perform(put("/incidentes/{id}/cerrar", cerrado).param("solucion", "Resuelto"))
                .andExpect(status().isOk());
        long abierto = crearYObtenerId(disco());

        mvc.perform(get("/incidentes").param("q", "disco").param("estado", "ABIERTO"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(abierto));
    }

    @Test
    void elSignoDePorcentajeNoEsUnComodin() throws Exception {
        crearYObtenerId(disco());

        mvc.perform(get("/incidentes").param("q", "%"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // Historial

    @Test
    void alCrearDejaUnRegistroCreado() throws Exception {
        long id = crearYObtenerId(disco());

        mvc.perform(get("/incidentes/{id}/historial", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].accion").value("CREADO"))
                .andExpect(jsonPath("$[0].detalle").isEmpty());
    }

    @Test
    @WithMockUser(username = "laura", roles = "ADMINISTRADOR")
    void elAutorQuedaRegistradoConQuienHizoLaSesion() throws Exception {
        long id = crearYObtenerId(disco());

        mvc.perform(get("/incidentes/{id}/historial", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].autor").value("laura"));
    }

    @Test
    void asignarDosVecesYCerrarDejaCuatroRegistrosEnOrden() throws Exception {
        long id = crearYObtenerId(disco());
        mvc.perform(put("/incidentes/{id}/asignar", id).param("responsable", "Laura"))
                .andExpect(status().isOk());
        mvc.perform(put("/incidentes/{id}/asignar", id).param("responsable", "Marta"))
                .andExpect(status().isOk());
        mvc.perform(put("/incidentes/{id}/cerrar", id).param("solucion", "Se reinició el servicio"))
                .andExpect(status().isOk());

        mvc.perform(get("/incidentes/{id}/historial", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].accion").value("CREADO"))
                .andExpect(jsonPath("$[1].accion").value("ASIGNADO"))
                .andExpect(jsonPath("$[1].detalle").value("Laura"))
                .andExpect(jsonPath("$[2].accion").value("ASIGNADO"))
                .andExpect(jsonPath("$[2].detalle").value("Marta"))
                .andExpect(jsonPath("$[3].accion").value("CERRADO"))
                .andExpect(jsonPath("$[3].detalle").value("Se reinició el servicio"));
    }

    @Test
    void elHistorialDeUnIdInexistenteDa404() throws Exception {
        mvc.perform(get("/incidentes/{id}/historial", 999999))
                .andExpect(status().isNotFound());
    }

    @Test
    void unCierreRepetidoNoAgregaRegistro() throws Exception {
        long id = crearYObtenerId(disco());
        mvc.perform(put("/incidentes/{id}/cerrar", id).param("solucion", "Resuelto"))
                .andExpect(status().isOk());

        mvc.perform(put("/incidentes/{id}/cerrar", id).param("solucion", "Resuelto"))
                .andExpect(status().isConflict());

        mvc.perform(get("/incidentes/{id}/historial", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    // Tiempos de atención

    @ParameterizedTest
    @CsvSource({"Correo caido, 4", "Disco lleno, 24", "Impresora lenta, 72"})
    void laFechaLimiteDependeDeLaPrioridad(String titulo, long horas) throws Exception {
        long id = crearYObtenerId("""
                {"titulo": "%s", "servidorId": %d}
                """.formatted(titulo, servidorId));

        Incidente incidente = repositorio.findById(id).orElseThrow();
        assertEquals(Duration.ofHours(horas),
                Duration.between(incidente.getFechaCreacion(), incidente.getFechaLimite()));
    }

    @Test
    void unAbiertoFueraDePlazoEstaVencido() throws Exception {
        crear(disco()).andExpect(jsonPath("$.vencido").value(false));
        long id = repositorio.findAll().getFirst().getId();
        ponerFechaLimite(id, haceHoras(1));

        mvc.perform(get("/incidentes"))
                .andExpect(jsonPath("$[0].vencido").value(true));
    }

    // Las dos fechas quedan en el pasado: si se comparara con la hora actual, fallaría.
    @Test
    void unCerradoATiempoNoEstaVencidoAunquePaseElTiempo() throws Exception {
        long id = crearYObtenerId(disco());
        mvc.perform(put("/incidentes/{id}/cerrar", id).param("solucion", "Resuelto"))
                .andExpect(status().isOk());
        Incidente incidente = repositorio.findById(id).orElseThrow();
        incidente.setFechaCierre(haceHoras(2));
        incidente.setFechaLimite(haceHoras(1));
        repositorio.save(incidente);

        mvc.perform(get("/incidentes"))
                .andExpect(jsonPath("$[0].vencido").value(false));
        mvc.perform(get("/incidentes").param("vencidos", "true"))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void unIncidenteSinFechaLimiteNoEstaVencido() throws Exception {
        long id = crearYObtenerId(disco());
        ponerFechaLimite(id, null);

        mvc.perform(get("/incidentes"))
                .andExpect(jsonPath("$[0].vencido").value(false));
        mvc.perform(get("/incidentes").param("vencidos", "true"))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void elFiltroDevuelveSoloLosVencidosAbiertosOCerradosTarde() throws Exception {
        long cerradoTarde = crearYObtenerId(disco());
        ponerFechaLimite(cerradoTarde, haceHoras(1));
        mvc.perform(put("/incidentes/{id}/cerrar", cerradoTarde).param("solucion", "Resuelto"))
                .andExpect(status().isOk());
        long abiertoTarde = crearYObtenerId(disco());
        ponerFechaLimite(abiertoTarde, haceHoras(1));
        crearYObtenerId("""
                {"titulo": "Correo caido", "servidorId": %d}
                """.formatted(servidorId));

        mvc.perform(get("/incidentes").param("vencidos", "true").param("tamano", "1"))
                .andExpect(jsonPath("$[0].id").value(cerradoTarde))
                .andExpect(header().string("X-Total-Count", "2"));
        mvc.perform(get("/incidentes").param("vencidos", "true").param("estado", "ABIERTO"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(abiertoTarde));
        mvc.perform(get("/incidentes"))
                .andExpect(jsonPath("$.length()").value(3));
    }

    private static Instant haceHoras(long horas) {
        return Instant.now().minus(horas, ChronoUnit.HOURS);
    }

    private void ponerFechaLimite(long id, Instant fechaLimite) {
        Incidente incidente = repositorio.findById(id).orElseThrow();
        incidente.setFechaLimite(fechaLimite);
        repositorio.save(incidente);
    }

    private long crearCliente(String nombre) {
        Cliente cliente = new Cliente();
        cliente.setNombre(nombre);
        return clientes.save(cliente).getId();
    }

    private long crearServidor(String nombre, long clienteId) {
        Servidor servidor = new Servidor();
        servidor.setNombre(nombre);
        servidor.setCliente(clientes.findById(clienteId).orElseThrow());
        return servidores.save(servidor).getId();
    }

    private ResultActions crear(String json) throws Exception {
        return mvc.perform(post("/incidentes").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private long crearYObtenerId(String json) throws Exception {
        String respuesta = crear(json).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.<Number>read(respuesta, "$.id").longValue();
    }
}
