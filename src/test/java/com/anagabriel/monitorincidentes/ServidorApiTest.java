package com.anagabriel.monitorincidentes;

import org.junit.jupiter.api.AfterEach;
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
class ServidorApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ServidorRepository repositorio;

    @Autowired
    private ClienteRepository clientes;

    @BeforeEach
    void limpiar() {
        repositorio.deleteAll();
        clientes.deleteAll();
    }

    @AfterEach
    void limpiarDespues() {
        repositorio.deleteAll();
        clientes.deleteAll();
    }

    @Test
    void creaUnServidorParaUnClienteExistente() throws Exception {
        long clienteId = crearCliente("Comercial Andina");

        crear(clienteId, "Srv Facturacion")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Srv Facturacion"))
                .andExpect(jsonPath("$.clienteId").value(clienteId))
                .andExpect(jsonPath("$.clienteNombre").value("Comercial Andina"));
    }

    @Test
    void rechazaUnNombreEnBlanco() throws Exception {
        long clienteId = crearCliente("Comercial Andina");

        crear(clienteId, " ").andExpect(status().isBadRequest());
    }

    @Test
    void rechazaUnClienteQueNoExiste() throws Exception {
        crear(999999L, "Srv Facturacion").andExpect(status().isBadRequest());
    }

    @Test
    void rechazaUnDuplicadoEnElMismoCliente() throws Exception {
        long clienteId = crearCliente("Comercial Andina");
        crear(clienteId, "Srv Facturacion").andExpect(status().isCreated());

        crear(clienteId, "srv facturacion").andExpect(status().isConflict());
    }

    @Test
    void permiteElMismoNombreEnOtroCliente() throws Exception {
        long primero = crearCliente("Comercial Andina");
        long segundo = crearCliente("Zona Franca");
        crear(primero, "Srv Facturacion").andExpect(status().isCreated());

        crear(segundo, "Srv Facturacion").andExpect(status().isCreated());
    }

    @Test
    void listaOrdenadaPorNombre() throws Exception {
        long clienteId = crearCliente("Comercial Andina");
        crear(clienteId, "Srv Zeta").andExpect(status().isCreated());
        crear(clienteId, "Srv Alfa").andExpect(status().isCreated());

        mvc.perform(get("/servidores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Srv Alfa"))
                .andExpect(jsonPath("$[1].nombre").value("Srv Zeta"));
    }

    private long crearCliente(String nombre) {
        Cliente cliente = new Cliente();
        cliente.setNombre(nombre);
        return clientes.save(cliente).getId();
    }

    private ResultActions crear(Long clienteId, String nombre) throws Exception {
        String json = "{\"nombre\": \"%s\", \"clienteId\": %d}".formatted(nombre, clienteId);
        return mvc.perform(post("/servidores").contentType(MediaType.APPLICATION_JSON).content(json));
    }
}
