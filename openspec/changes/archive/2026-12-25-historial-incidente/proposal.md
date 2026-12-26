## Why
Hoy un incidente solo muestra cómo está ahora. Si se reasigna, se pierde quién lo tenía antes y
cuándo cambió. El historial deja el recorrido de cada incidente.

## What Changes
- Cada vez que un incidente se crea, se asigna o se cierra, se guarda un registro.
- Se puede consultar con `GET /incidentes/{id}/historial`.
- Los incidentes anteriores empiezan sin historial; no se inventan registros.
- Migración nueva de Flyway.

## Capabilities

### New Capabilities
- `historial`: registro y consulta de los cambios de cada incidente.

### Modified Capabilities

## Impact
Entidad, repositorio y DTO nuevos; cambios en el servicio y el controlador de incidentes;
migración `V9`, pruebas JUnit, casos de Postman y README. Las rutas actuales no cambian.
