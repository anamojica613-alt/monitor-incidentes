package com.anagabriel.monitorincidentes;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/incidentes")
public class IncidenteController {

    private final IncidenteService servicio;

    public IncidenteController(IncidenteService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<Incidente> listar() {
        return servicio.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Incidente crear(@Valid @RequestBody Incidente incidente) {
        return servicio.crear(incidente);
    }

    @PutMapping("/{id}/asignar")
    public Incidente asignar(@PathVariable Long id, @RequestParam String responsable) {
        return servicio.asignar(id, responsable);
    }

    @PutMapping("/{id}/cerrar")
    public Incidente cerrar(@PathVariable Long id) {
        return servicio.cerrar(id);
    }
}
