package com.anagabriel.monitorincidentes;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@Transactional
public class IncidenteService {

    private final IncidenteRepository repositorio;
    private final ServidorRepository servidores;

    public IncidenteService(IncidenteRepository repositorio, ServidorRepository servidores) {
        this.repositorio = repositorio;
        this.servidores = servidores;
    }

    @Transactional(readOnly = true)
    public Page<Incidente> listar(Estado estado, String q, int pagina, int tamano) {
        if (pagina < 0 || tamano < 1 || tamano > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La página no puede ser negativa y el tamaño va de 1 a 100");
        }
        return repositorio.buscar(estado, q.strip(), PageRequest.of(pagina, tamano));
    }

    public Incidente crear(NuevoIncidente datos) {
        String titulo = datos.titulo().strip();
        Servidor servidor = servidores.findById(datos.servidorId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "El servidor no existe"));
        if (repositorio.existsByTituloIgnoreCaseAndServidorRegistradoIdAndEstadoNot(
                titulo, servidor.getId(), Estado.CERRADO)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un incidente sin cerrar igual");
        }
        Incidente incidente = new Incidente();
        incidente.setTitulo(titulo);
        incidente.setServidor(servidor.getNombre());
        incidente.setServidorRegistrado(servidor);
        incidente.setPrioridad(Prioridad.segunTitulo(titulo));
        incidente.setFechaCreacion(ahora());
        try {
            // saveAndFlush obliga a enviar el INSERT ya, dentro de este try.
            // Con solo save(), Spring lo manda al terminar el método, fuera de aquí.
            return repositorio.saveAndFlush(incidente);
        } catch (DataIntegrityViolationException e) {
            // Dos peticiones a la vez pasaron el "exists" de arriba; el índice de la base
            // es quien de verdad lo impide.
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un incidente sin cerrar igual");
        }
    }

    public Incidente asignar(Long id, String responsable) {
        if (responsable.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El responsable es obligatorio");
        }
        Incidente incidente = buscarSinCerrar(id);
        incidente.setResponsable(responsable);
        incidente.setEstado(Estado.ASIGNADO);
        return repositorio.save(incidente);
    }

    public Incidente cerrar(Long id) {
        Incidente incidente = buscarSinCerrar(id);
        incidente.setEstado(Estado.CERRADO);
        incidente.setFechaCierre(ahora());
        return repositorio.save(incidente);
    }

    // La base guarda microsegundos; así la respuesta y la base coinciden.
    private static Instant ahora() {
        return Instant.now().truncatedTo(ChronoUnit.MICROS);
    }

    private Incidente buscarSinCerrar(Long id) {
        Incidente incidente = repositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe"));
        if (incidente.getEstado() == Estado.CERRADO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya está cerrado");
        }
        return incidente;
    }
}
