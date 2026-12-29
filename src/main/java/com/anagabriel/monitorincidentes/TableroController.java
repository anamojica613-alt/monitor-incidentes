package com.anagabriel.monitorincidentes;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Las rutas del tablero (Angular) no existen como archivos propios: todas sirven
 * el mismo index.html, y el router de Angular decide qué mostrar según la URL.
 * Sin este reenvío, recargar la página estando en /resumen daría 404: el servidor
 * no tiene ningún archivo que se llame así.
 *
 * /incidente/** (singular) es a propósito distinto de /incidentes/** (plural, la
 * API real): si la página del tablero usara el mismo prefijo que la API, esta
 * misma ruta (GET /incidentes/5) ya está tomada por IncidenteController, y
 * entrar a esa URL directo (o recargarla) le pegaría a la API en vez de al tablero.
 */
@Controller
public class TableroController {

    @GetMapping({"/login", "/resumen", "/lista", "/incidente/**"})
    public String tablero() {
        return "forward:/index.html";
    }
}
