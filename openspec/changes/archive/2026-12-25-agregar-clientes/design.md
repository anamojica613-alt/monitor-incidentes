## Context
El esquema lo crea Flyway. `db/migration` es común (H2 y PostgreSQL) y
`db/migration-postgresql` solo la usa la aplicación real. Ya existen `V1` y `V2`.

## Goals / Non-Goals
**Goals:** registrar y listar clientes, con nombre único.
**Non-Goals:** editar o borrar clientes, paginar la lista, servidores e historial.

## Plan de la fase (un cambio a la vez)
Cada uno tendrá su propia propuesta, que se aprueba antes de programar.

| Orden | Cambio | Qué hace | Migraciones previstas |
|---|---|---|---|
| 1 | `agregar-clientes` (este) | Registrar y listar clientes | `V3`, `V4` |
| 2 | `agregar-servidores` | Registrar servidores de un cliente | tabla `servidor` con `cliente_id` |
| 3 | `vincular-incidente-servidor` | El incidente apunta a un servidor registrado | `servidor_id` en `incidente` y traspaso de los datos actuales |
| 4 | `historial-incidente` | Guardar y consultar cada cambio del incidente | tabla `historial_incidente` |

Los números de `V5` en adelante se asignan al proponer cada cambio.

## Decisions
- **Misma estructura que incidentes:** entidad, DTO (`record`), repositorio, servicio y controlador.
- **`V3__crear_tabla_cliente.sql`** en `db/migration`: `id` autogenerado y `nombre varchar(100) not null`.
- **`V4__indice_unico_nombre_cliente.sql`** en `db/migration-postgresql`: índice único sobre
  `lower(nombre)`, porque H2 no admite índices sobre una expresión.
- **Doble control del duplicado:** el servicio pregunta antes (mensaje claro) y el índice
  lo garantiza ante peticiones simultáneas. Ambos responden 409.
- No se modifican `V1` ni `V2`: Flyway guarda su huella y fallaría al arrancar.

## Risks / Trade-offs
- El índice único no lo cubren las pruebas JUnit; se comprueba a mano contra PostgreSQL.
- La lista sin páginas crece sin límite; es aceptable con datos de prueba.
