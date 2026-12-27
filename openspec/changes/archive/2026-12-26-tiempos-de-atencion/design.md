## Context
La prioridad se calcula al crear (`Prioridad.segunTitulo`) y las fechas están en UTC.

## Goals / Non-Goals
**Goals:** saber qué incidentes se pasaron de su plazo.
**Non-Goals:** avisos, horarios laborales, plazos configurables y pausar el plazo.

## Decisions
- **`V12__agregar_fecha_limite_a_incidente.sql`** (`db/migration`): columna opcional `fecha_limite`.
- **El plazo vive en el enum `Prioridad`**, junto a la regla que la calcula.
- **`fechaLimite` se guarda; `vencido` se calcula**, porque cambia solo con el paso del tiempo.
- **Vencido:** abierto y la hora actual pasó la fecha límite, o cerrado después de ella.
- **El filtro se hace en la consulta**, para que las páginas y `X-Total-Count` sigan siendo correctos.

## Risks / Trade-offs
- Cambiar un plazo no afecta a los incidentes ya creados.
