package com.anagabriel.monitorincidentes;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Las rutas del tablero (Angular) no existen como archivos propios: todas sirven
 * el mismo index.html, y el router de Angular decide qué mostrar según la URL.
 * Sin este reenvío, recargar la página estando en /resumen daría 404: el servidor
 * no tiene ningún archivo que se llame así.
 */
@Controller
public class TableroController {

    @GetMapping({"/login", "/resumen", "/lista"})
    public String tablero() {
        return "forward:/index.html";
    }
}
