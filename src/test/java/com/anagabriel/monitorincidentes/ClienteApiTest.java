package com.anagabriel.monitorincidentes;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Prueba de integración: arranca Spring y H2, y llama a las rutas sin abrir un puerto.
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(roles = "ADMINISTRADOR")
class ClienteApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ClienteRepository repositorio;

    @BeforeEach
    void limpiar() {
        repositorio.deleteAll();
    }

    @Test
    void respondeListaVaciaSinClientes() throws Exception {
        mvc.perform(get("/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void creaUnClienteSinLosEspacios() throws Exception {
        crear("""
                {"nombre": " Comercial Andina "}
                """)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Comercial Andina"));
    }

    @Test
    void rechazaUnNombreEnBlanco() throws Exception {
        crear("""
                {"nombre": " "}
                """).andExpect(status().isBadRequest());
    }

    @Test
    void rechazaUnNombreDeMasDeCienCaracteres() throws Exception {
        String nombre = "a".repeat(101);
        crear("{\"nombre\": \"%s\"}".formatted(nombre))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rechazaUnDuplicadoSinImportarMayusculas() throws Exception {
        crear("""
                {"nombre": "Comercial Andina"}
                """).andExpect(status().isCreated());

        crear("""
                {"nombre": "comercial andina"}
                """).andExpect(status().isConflict());
    }

    @Test
    void listaOrdenadaPorNombre() throws Exception {
        crear("""
                {"nombre": "Zona Franca"}
                """).andExpect(status().isCreated());
        crear("""
                {"nombre": "Andina"}
                """).andExpect(status().isCreated());

        mvc.perform(get("/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Andina"))
                .andExpect(jsonPath("$[1].nombre").value("Zona Franca"));
    }

    private ResultActions crear(String json) throws Exception {
        return mvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content(json));
    }
}
