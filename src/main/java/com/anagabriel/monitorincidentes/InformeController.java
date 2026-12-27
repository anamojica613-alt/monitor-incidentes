package com.anagabriel.monitorincidentes;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/informes")
public class InformeController {

    private final InformeService servicio;

    public InformeController(InformeService servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/resumen")
    public ResumenRespuesta resumen() {
        return servicio.resumen();
    }
}
