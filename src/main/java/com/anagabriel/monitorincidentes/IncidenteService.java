package com.anagabriel.monitorincidentes;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@Transactional
public class IncidenteService {

    private final IncidenteRepository repositorio;

    public IncidenteService(IncidenteRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Transactional(readOnly = true)
    public List<Incidente> listar(Estado estado, String q) {
        return repositorio.buscar(estado, q.strip());
    }

    public Incidente crear(NuevoIncidente datos) {
        String titulo = datos.titulo().strip();
        String servidor = datos.servidor().strip();
        if (repositorio.existsByTituloIgnoreCaseAndServidorIgnoreCaseAndEstadoNot(titulo, servidor, Estado.CERRADO)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un incidente sin cerrar igual");
        }
        Incidente incidente = new Incidente();
        incidente.setTitulo(titulo);
        incidente.setServidor(servidor);
        incidente.setPrioridad(Prioridad.segunTitulo(titulo));
        incidente.setFechaCreacion(ahora());
        return repositorio.save(incidente);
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
