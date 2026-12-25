## Why

Hoy, para ejecutar el proyecto hay que instalar Java y PostgreSQL y crear la base a mano. Con Docker, cualquiera puede levantar la API y su base de datos con un solo comando.

## What Changes

- `Dockerfile` para construir la imagen de la API.
- `compose.yaml` para levantar la API junto con PostgreSQL.
- Las credenciales se leen de un archivo `.env` que no se sube al repositorio.

## Capabilities

### New Capabilities

- `ejecucion`: cómo se levanta la aplicación con contenedores.

### Modified Capabilities

Ninguna.

## Impact

Archivos nuevos en la raíz y una sección en el README. No cambia el código Java.
