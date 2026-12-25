## Context
Hibernate crea las tablas en H2 cada vez que arranca la aplicación.

## Goals / Non-Goals
**Goals:** datos que se conservan y esquema versionado.
**Non-Goals:** clientes, servidores, aplicaciones e historial (cambios siguientes de la fase 3); Docker.

## Decisions
- **Flyway** para las migraciones, parecido a las migraciones de Entity Framework.
  Hibernate solo valida el esquema (`ddl-auto=validate`).
  Alternativa descartada: `ddl-auto=update`, porque no deja historial de los cambios.
- **Credenciales** con las variables `DB_USER` y `DB_PASSWORD`.
- **H2 en las pruebas**, con su propia configuración en `src/test/resources`.
- **Índice único parcial** en PostgreSQL sobre título y servidor para incidentes sin cerrar.
  Va en una carpeta de migraciones propia de PostgreSQL, porque H2 no lo admite.
  Si la base rechaza el duplicado, la API responde 409.

## Risks / Trade-offs
- H2 no se comporta igual que PostgreSQL. La colección de Postman se ejecuta contra PostgreSQL.
- El índice único no lo cubren las pruebas JUnit; se comprueba a mano.
