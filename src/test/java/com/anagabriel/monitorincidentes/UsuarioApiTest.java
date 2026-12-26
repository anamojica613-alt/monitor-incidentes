package com.anagabriel.monitorincidentes;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Prueba de integración: arranca Spring y H2, y llama a las rutas sin abrir un puerto.
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(roles = "ADMINISTRADOR")
class UsuarioApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UsuarioRepository repositorio;

    @Autowired
    private PasswordEncoder codificador;

    @BeforeEach
    void limpiar() {
        repositorio.deleteAll();
    }

    @Test
    void creaUnUsuarioSinLosEspaciosYEnMinusculas() throws Exception {
        crear("""
                {"nombreUsuario": " Laura ", "contrasena": "clave1234", "rol": "TECNICO"}
                """)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombreUsuario").value("laura"))
                .andExpect(jsonPath("$.contrasena").doesNotExist())
                .andExpect(jsonPath("$.contrasenaHash").doesNotExist());
    }

    @Test
    void guardaElHashYNoLaContrasena() throws Exception {
        crear("""
                {"nombreUsuario": "laura", "contrasena": "clave1234", "rol": "TECNICO"}
                """).andExpect(status().isCreated());

        Usuario guardado = repositorio.findAllByOrderByNombreUsuario().get(0);
        assertNotEquals("clave1234", guardado.getContrasenaHash());
        assertTrue(codificador.matches("clave1234", guardado.getContrasenaHash()));
    }

    @Test
    void rechazaUnDuplicadoSinImportarMayusculas() throws Exception {
        crear("""
                {"nombreUsuario": "laura", "contrasena": "clave1234", "rol": "TECNICO"}
                """).andExpect(status().isCreated());

        crear("""
                {"nombreUsuario": "LAURA", "contrasena": "otraClave1", "rol": "TECNICO"}
                """).andExpect(status().isConflict());
    }

    @Test
    void rechazaUnaContrasenaDeSieteCaracteres() throws Exception {
        crear("""
                {"nombreUsuario": "laura", "contrasena": "clave12", "rol": "TECNICO"}
                """).andExpect(status().isBadRequest());
    }

    @Test
    void rechazaUnaContrasenaDeTreintaYSieteEnies() throws Exception {
        // 37 caracteres, pero 74 bytes en UTF-8: pasa el @Size (cuenta caracteres) y lo
        // atrapa el chequeo en bytes del servicio.
        String contrasena = "ñ".repeat(37);
        crear("{\"nombreUsuario\": \"laura\", \"contrasena\": \"%s\", \"rol\": \"TECNICO\"}".formatted(contrasena))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rechazaUnRolInventado() throws Exception {
        crear("""
                {"nombreUsuario": "laura", "contrasena": "clave1234", "rol": "SUPERUSUARIO"}
                """).andExpect(status().isBadRequest());
    }

    @Test
    void rechazaSinRol() throws Exception {
        crear("""
                {"nombreUsuario": "laura", "contrasena": "clave1234"}
                """).andExpect(status().isBadRequest());
    }

    @Test
    void listaOrdenadaPorNombreYSinHashes() throws Exception {
        crear("""
                {"nombreUsuario": "zulma", "contrasena": "clave1234", "rol": "TECNICO"}
                """).andExpect(status().isCreated());
        crear("""
                {"nombreUsuario": "andrea", "contrasena": "clave1234", "rol": "TECNICO"}
                """).andExpect(status().isCreated());

        mvc.perform(get("/usuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombreUsuario").value("andrea"))
                .andExpect(jsonPath("$[1].nombreUsuario").value("zulma"))
                .andExpect(jsonPath("$[0].contrasena").doesNotExist())
                .andExpect(jsonPath("$[0].contrasenaHash").doesNotExist());
    }

    private ResultActions crear(String json) throws Exception {
        return mvc.perform(post("/usuarios").contentType(MediaType.APPLICATION_JSON).content(json));
    }
}
