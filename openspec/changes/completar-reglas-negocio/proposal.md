## Why
Faltan las reglas de negocio y hay dos fallos comprobados: un POST con `id` sobrescribe un
incidente existente (incluso cerrado) y se puede asignar un responsable vacío.

## What Changes
- Rechazar un incidente repetido sin cerrar (409).
- Guardar fecha de creación y de cierre.
- Filtrar con `GET /incidentes?estado=`.
- Ignorar los campos que controla el servidor al crear (corrige la sobrescritura).
- Rechazar un responsable vacío (400).
- Errores con un formato JSON uniforme.
- Mover las reglas a `IncidenteService`.
- Pruebas automáticas con JUnit.

## Capabilities

### New Capabilities

### Modified Capabilities
- `gestion-incidentes`: nuevas reglas y validaciones.

## Impact
Controlador, entidad, repositorio, un servicio nuevo, pruebas y README.
Las rutas actuales se mantienen. No se agregan dependencias.
