package com.anagabriel.monitorincidentes;

import java.util.Map;

/** El resumen de los incidentes: totales, por estado, por prioridad y vencidos. */
public record ResumenRespuesta(long total, Map<Estado, Long> porEstado, Map<Prioridad, Long> porPrioridad,
                                long vencidos) {
}
