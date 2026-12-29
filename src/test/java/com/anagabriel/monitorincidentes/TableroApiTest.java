package com.anagabriel.monitorincidentes;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// La página del tablero (Angular) debe verse sin iniciar sesión; lo que pide
// token es lo que esa página llama después, no la página en sí.
@SpringBootTest
@AutoConfigureMockMvc
class TableroApiTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void loginSeVeSinToken() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk());
    }

    @Test
    void resumenYListaSeVenSinToken() throws Exception {
        mvc.perform(get("/resumen")).andExpect(status().isOk());
        mvc.perform(get("/lista")).andExpect(status().isOk());
    }

    @Test
    void incidentesSigueExigiendoToken() throws Exception {
        mvc.perform(get("/incidentes")).andExpect(status().isUnauthorized());
    }

    // /incidente (singular) es la página del tablero; /incidentes (plural) es la API.
    // Si compartieran el mismo prefijo, entrar directo a esta URL (o recargarla)
    // le pegaría a la API en vez de mostrar el tablero.
    @Test
    void detalleYNuevoIncidenteSeVenSinToken() throws Exception {
        mvc.perform(get("/incidente/5")).andExpect(status().isOk());
        mvc.perform(get("/incidente/nuevo")).andExpect(status().isOk());
    }
}
