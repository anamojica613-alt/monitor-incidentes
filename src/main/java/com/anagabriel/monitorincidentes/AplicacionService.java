package com.anagabriel.monitorincidentes;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class AplicacionService {

    private final AplicacionRepository repositorio;
    private final ServidorRepository servidores;
    private final UsuarioRepository usuarios;

    public AplicacionService(AplicacionRepository repositorio, ServidorRepository servidores,
                              UsuarioRepository usuarios) {
        this.repositorio = repositorio;
        this.servidores = servidores;
        this.usuarios = usuarios;
    }

    @Transactional(readOnly = true)
    public List<AplicacionRespuesta> listar() {
        return repositorio.listarConServidorYResponsable().stream()
                .map(this::aRespuesta)
                .toList();
    }

    public AplicacionRespuesta crear(NuevaAplicacion datos) {
        String nombre = datos.nombre().strip();
        Servidor servidor = servidores.findById(datos.servidorId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "El servidor no existe"));
        Usuario responsable = usuarios.findById(datos.responsableId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "El responsable no existe"));
        if (responsable.getRol() == Rol.CONSULTA) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El responsable no puede ser de rol CONSULTA");
        }
        if (repositorio.existsByServidorIdAndNombreIgnoreCase(servidor.getId(), nombre)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una aplicación con ese nombre para ese servidor");
        }
        Aplicacion aplicacion = new Aplicacion();
        aplicacion.setNombre(nombre);
        aplicacion.setServidor(servidor);
        aplicacion.setResponsable(responsable);
        try {
            // saveAndFlush obliga a enviar el INSERT ya, dentro de este try.
            // Con solo save(), Spring lo manda al terminar el método, fuera de aquí.
            return aRespuesta(repositorio.saveAndFlush(aplicacion));
        } catch (DataIntegrityViolationException e) {
            // Dos peticiones a la vez pasaron el "exists" de arriba; el índice de la base
            // es quien de verdad lo impide.
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una aplicación con ese nombre para ese servidor");
        }
    }

    private AplicacionRespuesta aRespuesta(Aplicacion aplicacion) {
        return new AplicacionRespuesta(aplicacion.getId(), aplicacion.getNombre(),
                aplicacion.getServidor().getId(), aplicacion.getServidor().getNombre(),
                aplicacion.getResponsable().getId(), aplicacion.getResponsable().getNombreUsuario());
    }
}
