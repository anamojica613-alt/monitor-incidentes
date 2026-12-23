package com.anagabriel.monitorincidentes;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class IncidenteService {

    private final IncidenteRepository repositorio;

    public IncidenteService(IncidenteRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Transactional(readOnly = true)
    public List<Incidente> listar() {
        return repositorio.findAll();
    }

    public Incidente crear(NuevoIncidente datos) {
        Incidente incidente = new Incidente();
        incidente.setTitulo(datos.titulo());
        incidente.setServidor(datos.servidor());
        incidente.setPrioridad(Prioridad.segunTitulo(incidente.getTitulo()));
        return repositorio.save(incidente);
    }

    public Incidente asignar(Long id, String responsable) {
        Incidente incidente = buscarSinCerrar(id);
        incidente.setResponsable(responsable);
        incidente.setEstado(Estado.ASIGNADO);
        return repositorio.save(incidente);
    }

    public Incidente cerrar(Long id) {
        Incidente incidente = buscarSinCerrar(id);
        incidente.setEstado(Estado.CERRADO);
        return repositorio.save(incidente);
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
