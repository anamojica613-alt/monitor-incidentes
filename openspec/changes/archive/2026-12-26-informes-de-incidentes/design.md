## Context
Los incidentes tienen estado, prioridad y, tras `tiempos-de-atencion`, fecha límite.

## Goals / Non-Goals
**Goals:** ver el panorama en una sola petición.
**Non-Goals:** filtrar por fechas o cliente, exportar archivos y gráficas.

## Decisions
- **La base de datos cuenta** (consultas de conteo); no se cargan todos los incidentes en memoria.
- **Todos los estados y prioridades aparecen**, aunque su conteo sea cero.
- **`vencidos` usa la misma regla que el filtro de la lista**, para que las cifras coincidan.
- **`GET /informes/**` se agrega a las rutas de los tres roles**; si no, quedaría solo para administrador.

## Risks / Trade-offs
- El resumen se calcula en cada petición; con muchos datos convendría guardarlo un tiempo.
