## Why
Un servidor caído afecta a sistemas concretos, y hoy no se sabe cuáles son ni quién responde por ellos.

## What Changes
- Registrar y listar aplicaciones (`POST` y `GET /aplicaciones`): nombre, servidor y responsable.
- El responsable es un usuario registrado con rol ADMINISTRADOR o TECNICO.
- Al crear un incidente se puede indicar `aplicacionId`; es opcional y debe ser de ese servidor.
- Solo ADMINISTRADOR registra; los tres roles consultan.
- Migraciones `V13` a `V15`.

## Capabilities

### New Capabilities
- `aplicaciones`: aplicaciones, sus responsables y su vínculo con los incidentes.

### Modified Capabilities

## Impact
Entidad, repositorio, DTO, servicio y controlador nuevos; incidente, `SeguridadConfig`, pruebas,
Postman y README.
