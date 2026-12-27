## Context
Existen clientes, servidores, usuarios e incidentes ligados a un servidor.

## Goals / Non-Goals
**Goals:** saber qué aplicación afecta un incidente y quién responde por ella.
**Non-Goals:** editar o borrar, varios responsables y asignar el incidente automáticamente.

## Decisions
- **La aplicación pertenece a un servidor**; el cliente se obtiene a través de él.
- **`V13__crear_tabla_aplicacion.sql`**: `nombre varchar(100)`, `servidor_id` y `responsable_id`
  obligatorios, con llaves foráneas.
- **`V14__indice_unico_nombre_aplicacion.sql`** (`migration-postgresql`): nombre único por servidor,
  sin distinguir mayúsculas.
- **`V15__agregar_aplicacion_id_a_incidente.sql`**: columna opcional.
- **Responsable como llave a `usuario`**, no como texto: la base impide uno que no exista.
- **Respuesta con un DTO** que da el nombre del responsable, nunca datos de su contraseña.

## Risks / Trade-offs
- Una aplicación repartida en varios servidores se registra una vez por cada uno.
