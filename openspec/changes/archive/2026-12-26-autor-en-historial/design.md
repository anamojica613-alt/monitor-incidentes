## Context
El token identifica al usuario en `sub`. Va después de `permisos-por-rol`.

## Goals / Non-Goals
**Goals:** saber quién hizo cada cambio.
**Non-Goals:** filtrar el historial por usuario y completar registros antiguos.

## Decisions
- **`V11__agregar_autor_al_historial.sql`** (`db/migration`): `autor varchar(50)`, opcional.
- **Se guarda el nombre y no una llave a `usuario`:** el nombre no cambia y no hay borrado, y la
  bitácora conserva el dato tal como era.
- **El controlador obtiene el nombre con `Authentication.getName()`** y lo pasa al servicio, que así
  no depende de Spring Security.

## Risks / Trade-offs
- Si algún día se permite renombrar usuarios, el historial conservará el nombre anterior.
