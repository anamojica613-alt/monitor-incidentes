package com.anagabriel.monitorincidentes;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

// Crea el usuario "admin" al arrancar, solo la primera vez: si ya hay un administrador,
// no hace nada; si la contraseña no cumple las reglas o "admin" ya existe con otro rol,
// avisa en el log y tampoco crea nada (ver registrar-usuarios/Usuario para las mismas reglas).
@Component
public class AdministradorInicial implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdministradorInicial.class);

    private final UsuarioRepository repositorio;
    private final PasswordEncoder codificador;
    private final String contrasenaAdmin;

    public AdministradorInicial(UsuarioRepository repositorio, PasswordEncoder codificador,
                                 @Value("${admin.password}") String contrasenaAdmin) {
        this.repositorio = repositorio;
        this.codificador = codificador;
        this.contrasenaAdmin = contrasenaAdmin;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (repositorio.existsByRol(Rol.ADMINISTRADOR)) {
            return;
        }
        if (contrasenaAdmin.length() < 8 || contrasenaAdmin.getBytes(StandardCharsets.UTF_8).length > 72) {
            log.warn("No se creó el administrador inicial: ADMIN_PASSWORD no cumple las reglas de contraseña.");
            return;
        }
        if (repositorio.existsByNombreUsuario("admin")) {
            log.warn("No se creó el administrador inicial: ya existe un usuario 'admin' con otro rol.");
            return;
        }
        Usuario admin = new Usuario();
        admin.setNombreUsuario("admin");
        admin.setContrasenaHash(codificador.encode(contrasenaAdmin));
        admin.setRol(Rol.ADMINISTRADOR);
        repositorio.save(admin);
    }
}
