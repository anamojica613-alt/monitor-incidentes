## Why
Hoy un incidente solo guarda el nombre del servidor como texto. No se sabe de qué cliente es,
y el mismo servidor se puede escribir de varias formas. Antes de ordenar los servidores
necesitamos registrar a sus dueños: los clientes.

## What Changes
- Se puede registrar un cliente con su nombre (`POST /clientes`).
- Se pueden consultar los clientes (`GET /clientes`).
- No se admiten dos clientes con el mismo nombre.
- Migraciones nuevas de Flyway para la tabla `cliente`.
- Los incidentes no cambian.

## Capabilities

### New Capabilities
- `clientes`: registro y consulta de clientes.

### Modified Capabilities

## Impact
Clases nuevas de cliente, migraciones `V3` y `V4`, pruebas JUnit, casos de Postman y README.
Sin dependencias nuevas. Las rutas de incidentes no cambian.
