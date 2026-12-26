## Why
Con el inicio de sesión, cualquier usuario puede hacer todo, incluso crear un administrador.
Cada rol debe poder hacer solo lo que le corresponde.

## What Changes
- **BREAKING** Una petición con sesión pero sin permiso responde 403.

| Acción | ADMINISTRADOR | TECNICO | CONSULTA |
|---|---|---|---|
| Ver incidentes, historial, clientes y servidores | Sí | Sí | Sí |
| Crear, asignar y cerrar incidentes | Sí | Sí | No |
| Registrar clientes y servidores | Sí | No | No |
| Registrar y listar usuarios | Sí | No | No |

Sin migraciones.

## Capabilities

### New Capabilities
- `permisos`: qué puede hacer cada rol.

### Modified Capabilities

## Impact
`SeguridadConfig`, un manejador del 403, pruebas JUnit, casos de Postman y README.
La persona escribe el código Java, con pistas, y pide "revisa".
