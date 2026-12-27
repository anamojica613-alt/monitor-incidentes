## Why
Hoy no se sabe si un incidente lleva demasiado tiempo abierto. Cada prioridad necesita un plazo.

## What Changes
- Cada incidente nuevo recibe una fecha límite: ALTA 4 horas, MEDIA 24 y BAJA 72 (plazos inventados).
- Las respuestas incluyen `fechaLimite` y `vencido`.
- `GET /incidentes?vencidos=true` devuelve solo los vencidos.
- Los incidentes anteriores quedan sin fecha límite y no cuentan como vencidos.
- Migración `V12` de Flyway, después de `autor-en-historial`.

## Capabilities

### New Capabilities
- `tiempos-de-atencion`: fecha límite e incidentes vencidos.

### Modified Capabilities

## Impact
Migración, `Prioridad`, entidad, repositorio, servicio y controlador de incidentes, pruebas JUnit,
casos de Postman y README. La persona escribe el código Java, con pistas, y pide "revisa".
