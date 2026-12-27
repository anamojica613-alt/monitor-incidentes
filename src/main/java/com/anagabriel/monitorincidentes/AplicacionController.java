package com.anagabriel.monitorincidentes;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/aplicaciones")
public class AplicacionController {

    private final AplicacionService servicio;

    public AplicacionController(AplicacionService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<AplicacionRespuesta> listar() {
        return servicio.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AplicacionRespuesta crear(@Valid @RequestBody NuevaAplicacion datos) {
        return servicio.crear(datos);
    }
}
