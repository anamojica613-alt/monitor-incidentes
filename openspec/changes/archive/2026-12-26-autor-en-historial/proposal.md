## Why
El historial dice qué pasó y cuándo, pero no quién lo hizo.

## What Changes
- Cada registro nuevo del historial guarda el nombre del usuario que hizo el cambio.
- `GET /incidentes/{id}/historial` lo devuelve en `autor`.
- Los registros anteriores quedan sin autor; no se inventa.
- Migración `V11` de Flyway.

## Capabilities

### New Capabilities

### Modified Capabilities
- `historial`: cada registro incluye su autor.

## Impact
Migración, entidad, DTO, servicio y controlador de incidentes, pruebas JUnit, caso de Postman y README.
La persona escribe el código Java, con pistas, y pide "revisa".
