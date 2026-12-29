## Why
Sin un enlace, quien revise el portafolio tiene que instalar todo para ver algo.

## What Changes
- Una sola aplicación web en Render (plan gratuito) con la API y el tablero.
- Base de datos PostgreSQL en Neon (plan gratuito).
- El `Dockerfile` compila también el tablero; el puerto se toma de `PORT`.
- Va después de `tablero-angular`.

## Capabilities

### New Capabilities
- `publicacion`: la aplicación disponible en internet.

### Modified Capabilities

## Impact
`Dockerfile`, `application.properties`, `SeguridadConfig` (archivos del tablero), pruebas, README.
Sin migraciones.
