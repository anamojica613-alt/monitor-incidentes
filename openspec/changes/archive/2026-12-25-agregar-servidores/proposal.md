## Why
Ya se registran los clientes, pero no sus servidores: en los incidentes el servidor sigue siendo
un texto libre. Para poder vincularlos después, primero hay que registrar cada servidor y decir
de qué cliente es.

## What Changes
- Se puede registrar un servidor de un cliente (`POST /servidores`).
- Se pueden consultar los servidores con el nombre de su cliente (`GET /servidores`).
- Un cliente no puede tener dos servidores con el mismo nombre.
- Migraciones nuevas de Flyway para la tabla `servidor`.
- Los incidentes no cambian.

## Capabilities

### New Capabilities
- `servidores`: registro y consulta de los servidores de cada cliente.

### Modified Capabilities

## Impact
Clases nuevas de servidor, migraciones `V5` y `V6`, pruebas JUnit, casos de Postman y README.
Sin dependencias nuevas. Las rutas de clientes e incidentes no cambian.
