package com.anagabriel.monitorincidentes;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository repositorio;
    private final PasswordEncoder codificador;

    public UsuarioService(UsuarioRepository repositorio, PasswordEncoder codificador) {
        this.repositorio = repositorio;
        this.codificador = codificador;
    }

    @Transactional(readOnly = true)
    public List<UsuarioRespuesta> listar() {
        return repositorio.findAllByOrderByNombreUsuario().stream()
                .map(u -> new UsuarioRespuesta(u.getId(), u.getNombreUsuario(), u.getRol()))
                .toList();
    }

    public UsuarioRespuesta crear(NuevoUsuario datos) {
        String nombreUsuario = datos.nombreUsuario().strip().toLowerCase(Locale.ROOT);
        if (datos.contrasena().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña no puede pasar de 72 bytes");
        }
        if (repositorio.existsByNombreUsuario(nombreUsuario)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un usuario con ese nombre");
        }
        Usuario usuario = new Usuario();
        usuario.setNombreUsuario(nombreUsuario);
        usuario.setContrasenaHash(codificador.encode(datos.contrasena()));
        usuario.setRol(datos.rol());
        Usuario guardado;
        try {
            // saveAndFlush obliga a enviar el INSERT ya, dentro de este try.
            // Con solo save(), Spring lo manda al terminar el método, fuera de aquí.
            guardado = repositorio.saveAndFlush(usuario);
        } catch (DataIntegrityViolationException e) {
            // Dos peticiones a la vez pasaron el "exists" de arriba; el índice de la base
            // es quien de verdad lo impide.
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un usuario con ese nombre");
        }
        return new UsuarioRespuesta(guardado.getId(), guardado.getNombreUsuario(), guardado.getRol());
    }
}
