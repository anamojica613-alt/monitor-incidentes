package com.anagabriel.monitorincidentes;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/incidentes")
public class IncidenteController {

    private final IncidenteService servicio;

    public IncidenteController(IncidenteService servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/{id}")
    public Incidente obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @GetMapping
    public ResponseEntity<List<Incidente>> listar(@RequestParam(required = false) Estado estado,
                                                  @RequestParam(defaultValue = "") String q,
                                                  @RequestParam(defaultValue = "false") boolean vencidos,
                                                  @RequestParam(defaultValue = "0") int pagina,
                                                  @RequestParam(defaultValue = "20") int tamano) {
        Page<Incidente> resultado = servicio.listar(estado, q, vencidos, pagina, tamano);
        return ResponseEntity.ok()
                .header("X-Total-Count", String.valueOf(resultado.getTotalElements()))
                .body(resultado.getContent());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Incidente crear(@Valid @RequestBody NuevoIncidente datos, Authentication authentication) {
        return servicio.crear(datos, authentication.getName());
    }

    @PutMapping("/{id}/asignar")
    public Incidente asignar(@PathVariable Long id, @RequestParam String responsable, Authentication authentication) {
        return servicio.asignar(id, responsable, authentication.getName());
    }

    @PutMapping("/{id}/cerrar")
    public Incidente cerrar(@PathVariable Long id, @RequestParam String solucion,
                             Authentication authentication) {
        return servicio.cerrar(id, solucion, authentication.getName());
    }

    @GetMapping("/{id}/historial")
    public List<CambioRespuesta> historial(@PathVariable Long id) {
        return servicio.historial(id);
    }
}
