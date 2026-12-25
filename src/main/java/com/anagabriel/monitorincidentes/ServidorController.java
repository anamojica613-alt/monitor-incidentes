package com.anagabriel.monitorincidentes;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/servidores")
public class ServidorController {

    private final ServidorService servicio;

    public ServidorController(ServidorService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<ServidorRespuesta> listar() {
        return servicio.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServidorRespuesta crear(@Valid @RequestBody NuevoServidor datos) {
        return servicio.crear(datos);
    }
}
