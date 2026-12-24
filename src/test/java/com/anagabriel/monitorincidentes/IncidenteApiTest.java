package com.anagabriel.monitorincidentes;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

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
class IncidenteApiTest {

    private static final String DISCO = """
            {"titulo": "Disco lleno", "servidor": "srv-prueba-01"}
            """;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private IncidenteRepository repositorio;

    @BeforeEach
    void limpiar() {
        repositorio.deleteAll();
    }

    // DTO

    @Test
    void alCrearIgnoraLosCamposQueControlaElServidor() throws Exception {
        long primero = crearYObtenerId(DISCO);

        crear("""
                {"id": %d, "titulo": "Otro", "servidor": "srv-prueba-02", "estado": "CERRADO",
                 "responsable": "x", "prioridad": "ALTA", "fechaCierre": "2000-01-01T00:00:00Z"}
                """.formatted(primero))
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
                {"titulo": " ", "servidor": "srv-prueba-01"}
                """).andExpect(status().isBadRequest());
    }

    // Duplicados

    @Test
    void rechazaUnDuplicadoAunqueCambienMayusculasYEspacios() throws Exception {
        crearYObtenerId(DISCO);

        crear("""
                {"titulo": "  DISCO LLENO ", "servidor": "SRV-PRUEBA-01 "}
                """).andExpect(status().isConflict());
    }

    @Test
    void rechazaUnDuplicadoDeUnIncidenteAsignado() throws Exception {
        long id = crearYObtenerId(DISCO);
        mvc.perform(put("/incidentes/{id}/asignar", id).param("responsable", "Laura"))
                .andExpect(status().isOk());

        crear(DISCO).andExpect(status().isConflict());
    }

    @Test
    void permiteElMismoTituloEnOtroServidor() throws Exception {
        crearYObtenerId(DISCO);

        crear("""
                {"titulo": "Disco lleno", "servidor": "srv-prueba-02"}
                """).andExpect(status().isCreated());
    }

    @Test
    void permiteRepetirCuandoElAnteriorEstaCerrado() throws Exception {
        long id = crearYObtenerId(DISCO);
        mvc.perform(put("/incidentes/{id}/cerrar", id)).andExpect(status().isOk());

        crear(DISCO).andExpect(status().isCreated());
    }

    // Responsable

    @Test
    void rechazaUnResponsableEnBlanco() throws Exception {
        long id = crearYObtenerId(DISCO);

        mvc.perform(put("/incidentes/{id}/asignar", id).param("responsable", " "))
                .andExpect(status().isBadRequest());

        assertEquals(Estado.ABIERTO, repositorio.findById(id).orElseThrow().getEstado());
    }

    // Páginas

    @Test
    void divideLaListaEnPaginas() throws Exception {
        crearYObtenerId(DISCO);
        crearYObtenerId("""
                {"titulo": "Disco lleno", "servidor": "srv-prueba-02"}
                """);
        long tercero = crearYObtenerId("""
                {"titulo": "Disco lleno", "servidor": "srv-prueba-03"}
                """);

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
        mvc.perform(put("/incidentes/{id}/cerrar", 999999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("No existe"));
    }

    // Fechas

    @Test
    void registraLaFechaDeCreacionYLuegoLaDeCierre() throws Exception {
        crear(DISCO)
                .andExpect(jsonPath("$.fechaCreacion").isNotEmpty())
                .andExpect(jsonPath("$.fechaCierre").isEmpty());
        long id = repositorio.findAll().getFirst().getId();

        mvc.perform(put("/incidentes/{id}/cerrar", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fechaCierre").isNotEmpty());
    }

    // Filtro por estado

    @Test
    void filtraPorEstado() throws Exception {
        long cerrado = crearYObtenerId(DISCO);
        mvc.perform(put("/incidentes/{id}/cerrar", cerrado)).andExpect(status().isOk());
        long abierto = crearYObtenerId(DISCO);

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
        long disco = crearYObtenerId(DISCO);
        long correo = crearYObtenerId("""
                {"titulo": "Correo caido", "servidor": "srv-correo"}
                """);

        mvc.perform(get("/incidentes").param("q", "DISCO"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(disco));
        mvc.perform(get("/incidentes").param("q", "srv-CORREO"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(correo));
    }

    @Test
    void combinaLaBusquedaConElEstado() throws Exception {
        long cerrado = crearYObtenerId(DISCO);
        mvc.perform(put("/incidentes/{id}/cerrar", cerrado)).andExpect(status().isOk());
        long abierto = crearYObtenerId(DISCO);

        mvc.perform(get("/incidentes").param("q", "disco").param("estado", "ABIERTO"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(abierto));
    }

    @Test
    void elSignoDePorcentajeNoEsUnComodin() throws Exception {
        crearYObtenerId(DISCO);

        mvc.perform(get("/incidentes").param("q", "%"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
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
