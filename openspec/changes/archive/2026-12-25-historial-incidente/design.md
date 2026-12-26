## Context
`IncidenteService` concentra las tres operaciones que cambian un incidente y es `@Transactional`.
Último cambio del plan de la fase.

## Goals / Non-Goals
**Goals:** saber qué le pasó a cada incidente y cuándo.
**Non-Goals:** saber qué usuario hizo el cambio (llega con la seguridad), editar o borrar
registros y reconstruir el historial de los incidentes anteriores.

## Decisions
- **`V9__crear_tabla_historial_incidente.sql`** (`db/migration`): `id`, `incidente_id` obligatorio
  con llave foránea, `accion varchar(20)` obligatoria, `detalle varchar(255)` y `fecha` obligatoria.
- **`accion` es un enum** (`CREADO`, `ASIGNADO`, `CERRADO`) guardado como texto, igual que `estado`.
- **El registro lo escribe el servicio**, en la misma transacción que el cambio: si algo falla,
  no queda ni el cambio ni el registro. Alternativa descartada: un trigger en la base, porque
  H2 y PostgreSQL lo escribirían distinto y la regla quedaría fuera del código.
- **Respuesta con un `record`** (`accion`, `detalle`, `fecha`).
- **Orden por `fecha` y después `id`**, para que sea estable.

## Risks / Trade-offs
- En las pruebas, el historial se borra antes que los incidentes.
- Un responsable de más de 255 caracteres ya falla hoy al guardar; no se cambia aquí.
