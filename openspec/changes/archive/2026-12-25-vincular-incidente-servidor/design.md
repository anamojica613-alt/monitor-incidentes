## Context
`incidente.servidor` es texto obligatorio. `V2` tiene un índice único sobre título y ese texto.
Tercer cambio del plan de la fase.

## Goals / Non-Goals
**Goals:** que los incidentes nuevos apunten a un servidor registrado, sin perder los anteriores.
**Non-Goals:** vincular a mano los anteriores, filtrar por cliente y el historial.

## Decisions
- **Datos anteriores sin vínculo.** `servidor_id` admite vacío en la base; la API lo exige al crear.
  Alternativa descartada: crear un cliente "Sin asignar" y servidores a partir de los textos,
  porque inventa datos que nadie registró.
- **La columna `servidor` se queda** y se llena con el nombre del servidor registrado: así la
  respuesta y la búsqueda no cambian.
- **`V7__agregar_servidor_id_a_incidente.sql`** (`db/migration`): agrega la columna y, en otra
  sentencia, la llave foránea (así lo admiten H2 y PostgreSQL).
- **`V8__indice_unico_titulo_servidor_id.sql`** (`db/migration-postgresql`): borra el índice de `V2`
  y crea uno sobre `lower(titulo), servidor_id` para los no cerrados. No se edita `V2`.
- **Relación** `@ManyToOne` `LAZY` opcional, oculta en el JSON con `@JsonIgnore`; se publica
  solo `servidorId`. No se crea un DTO de respuesta para no cambiar las demás rutas.
- **Servidor inexistente: 400**, igual que el cliente inexistente.

## Risks / Trade-offs
- Un incidente nuevo puede repetir a uno anterior sin vínculo; es aceptable con datos de prueba.
- Las pruebas de incidentes actuales cambian, y el borrado debe ser: incidentes, servidores, clientes.
- Toda la colección de Postman necesita crear cliente y servidores antes de `P01`.
- El nombre copiado quedaría desactualizado si más adelante se pudiera renombrar un servidor.
