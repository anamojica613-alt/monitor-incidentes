## Context
Ya existe `cliente` (`V3`, `V4`). Segundo cambio del plan de la fase.

## Goals / Non-Goals
**Goals:** registrar y listar servidores, cada uno de un cliente.
**Non-Goals:** editar o borrar, filtrar o paginar, y vincular los incidentes (cambio siguiente).

## Decisions
- **`V5__crear_tabla_servidor.sql`** (`db/migration`): `id`, `nombre varchar(100) not null` y
  `cliente_id bigint not null` con llave foránea a `cliente`.
- **`V6__indice_unico_nombre_servidor.sql`** (`db/migration-postgresql`): índice único sobre
  `cliente_id` y `lower(nombre)`.
- **Relación** `@ManyToOne` con carga perezosa (`LAZY`), como una propiedad de navegación de EF.
- **Respuesta con un `record`** (`id`, `nombre`, `clienteId`, `clienteNombre`) en vez de la entidad,
  para controlar qué se envía y no depender de la carga perezosa al convertir a JSON.
- **La lista trae el cliente en la misma consulta** (`join fetch`), para evitar una consulta por fila.
- **Cliente inexistente: 400**, porque el dato enviado es inválido; la ruta sí existe.
- **Nombre único por cliente**, no global: dos clientes pueden llamar igual a sus servidores.

## Risks / Trade-offs
- El vínculo con los incidentes tendrá que decidir qué hacer si un nombre existe en varios clientes.
- En las pruebas, la llave foránea obliga a borrar los servidores antes que los clientes.
- El índice único se comprueba a mano contra PostgreSQL.
