package com.anagabriel.monitorincidentes;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.EnumMap;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class InformeService {

    private final IncidenteRepository repositorio;

    public InformeService(IncidenteRepository repositorio) {
        this.repositorio = repositorio;
    }

    // Todos los estados y prioridades aparecen, aunque su conteo sea cero: por
    // eso se recorren los valores del enum en vez de agrupar solo lo que existe.
    public ResumenRespuesta resumen() {
        Map<Estado, Long> porEstado = new EnumMap<>(Estado.class);
        for (Estado estado : Estado.values()) {
            porEstado.put(estado, repositorio.countByEstado(estado));
        }
        Map<Prioridad, Long> porPrioridad = new EnumMap<>(Prioridad.class);
        for (Prioridad prioridad : Prioridad.values()) {
            porPrioridad.put(prioridad, repositorio.countByPrioridad(prioridad));
        }
        long vencidos = repositorio.contarVencidos(Instant.now());
        return new ResumenRespuesta(repositorio.count(), porEstado, porPrioridad, vencidos);
    }
}
