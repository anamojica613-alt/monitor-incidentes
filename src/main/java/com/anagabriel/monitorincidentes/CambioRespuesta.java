package com.anagabriel.monitorincidentes;

import java.time.Instant;

/** Un registro del historial de un incidente, tal como se devuelve. */
public record CambioRespuesta(Accion accion, String detalle, Instant fecha, String autor) {
}
