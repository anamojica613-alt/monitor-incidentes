## Why
La gestión de incidentes desde el tablero se programó antes de escribir su propuesta. Este cambio documenta, después de hecho, el comportamiento ya publicado.

## What Changes
- Cerrar un incidente exige una solución (hasta 255 caracteres), que queda en el historial.
- Al crear se puede enviar una observación (migración `V16`).
- Nueva ruta `GET /incidentes/{id}`.
- `TECNICO` puede listar usuarios para elegir responsable.
- El tablero permite ver el detalle, crear, asignar, cerrar, y avisa de vencimientos.

## Capabilities
### Modified Capabilities
- `gestion-incidentes`
- `historial`
- `permisos`
- `tablero`

## Impact
API (cerrar cambia de contrato), tablero Angular y base de datos (`V16`).
