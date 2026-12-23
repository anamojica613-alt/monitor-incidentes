package com.anagabriel.monitorincidentes;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/incidentes")
public class IncidenteController {

    private final IncidenteRepository repositorio;

    public IncidenteController(IncidenteRepository repositorio) {
        this.repositorio = repositorio;
    }

    @GetMapping
    public List<Incidente> listar() {
        return repositorio.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Incidente crear(@Valid @RequestBody Incidente incidente) {
        incidente.setEstado(Estado.ABIERTO);
        incidente.setResponsable(null);
        incidente.setPrioridad(Prioridad.segunTitulo(incidente.getTitulo()));
        return repositorio.save(incidente);
    }

    @PutMapping("/{id}/asignar")
    public Incidente asignar(@PathVariable Long id, @RequestParam String responsable) {
        Incidente incidente = buscarAbierto(id);
        incidente.setResponsable(responsable);
        incidente.setEstado(Estado.ASIGNADO);
        return repositorio.save(incidente);
    }

    @PutMapping("/{id}/cerrar")
    public Incidente cerrar(@PathVariable Long id) {
        Incidente incidente = buscarAbierto(id);
        incidente.setEstado(Estado.CERRADO);
        return repositorio.save(incidente);
    }

    private Incidente buscarAbierto(Long id) {
        Incidente incidente = repositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe"));
        if (incidente.getEstado() == Estado.CERRADO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya está cerrado");
        }
        return incidente;
    }
}
