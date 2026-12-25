## Why
El incidente guarda el servidor como texto libre, así que puede nombrar uno que no existe y no se
sabe de qué cliente es. Ya se registran los servidores; ahora el incidente debe apuntar a uno.

## What Changes
- **BREAKING:** `POST /incidentes` recibe `servidorId` en lugar de `servidor`.
- La respuesta agrega `servidorId` y conserva `servidor` con el nombre.
- El duplicado se decide por título y servidor registrado, no por el nombre escrito.
- Los incidentes anteriores se conservan como están, sin vínculo (`servidorId` vacío).
- Migraciones nuevas de Flyway.

## Capabilities

### New Capabilities

### Modified Capabilities
- `gestion-incidentes`: cómo se crea un incidente y cuándo está repetido.
- `persistencia`: la integridad ante peticiones simultáneas usa el servidor registrado.

## Impact
Entidad, DTO y servicio de incidentes, migraciones `V7` y `V8`, pruebas de las tres clases,
colección de Postman y README. Quien use `POST /incidentes` debe enviar `servidorId`.
