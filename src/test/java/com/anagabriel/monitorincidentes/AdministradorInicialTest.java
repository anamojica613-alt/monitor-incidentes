package com.anagabriel.monitorincidentes;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// No usa MockMvc ni hace peticiones HTTP: solo el repositorio y el codificador,
// así que pasa aunque las rutas estén devolviendo 401/403 por falta de autenticación
// (eso se arregla en las tareas 3.1 y 3.2, no aquí).
@SpringBootTest
class AdministradorInicialTest {

    @Autowired
    private UsuarioRepository repositorio;

    @Autowired
    private PasswordEncoder codificador;

    @BeforeEach
    void limpiar() {
        repositorio.deleteAll();
    }

    @Test
    void creaUnSoloAdminAunLlamandoRunDosVeces() {
        AdministradorInicial runner = new AdministradorInicial(repositorio, codificador, "claveAdmin123");

        runner.run(null);
        runner.run(null);

        List<Usuario> usuarios = repositorio.findAllByOrderByNombreUsuario();
        assertEquals(1, usuarios.size());
        Usuario admin = usuarios.get(0);
        assertEquals("admin", admin.getNombreUsuario());
        assertEquals(Rol.ADMINISTRADOR, admin.getRol());
        assertTrue(codificador.matches("claveAdmin123", admin.getContrasenaHash()));
    }
}
