## Why
Hoy cualquiera que llegue a la API puede crear, asignar y cerrar incidentes. Para protegerla,
primero hace falta saber quién puede entrar: usuarios con un rol y una contraseña que nadie
pueda leer, ni siquiera mirando la base de datos.

## What Changes
- Registrar usuarios con nombre de usuario, contraseña y rol (`POST /usuarios`).
- Listar usuarios sin mostrar contraseñas (`GET /usuarios`).
- La contraseña se guarda como hash BCrypt, nunca como texto.
- Migración `V10` de Flyway.

Todavía no hay inicio de sesión ni rutas protegidas: las rutas actuales no cambian.

La fase completa se divide en cambios, uno a la vez:

| # | Cambio | Qué agrega | Migración |
|---|---|---|---|
| 1 | `registrar-usuarios` (este) | Usuarios, roles y hash de contraseñas | `V10` |
| 2 | `iniciar-sesion-jwt` | Primer administrador, `POST /auth/login` y rutas que exigen token (401) | Ninguna |
| 3 | `permisos-por-rol` | Qué puede hacer cada rol (403) | Ninguna |
| 4 | `autor-en-historial` | El historial guarda qué usuario hizo cada cambio | `V11` |

Los cambios 2 a 4 tendrán su propia propuesta; pueden ajustarse.

## Capabilities

### New Capabilities
- `usuarios`: registro y consulta de usuarios y sus roles.

### Modified Capabilities

## Impact
Enum, entidad, repositorio, DTO, servicio y controlador nuevos; dependencia
`spring-security-crypto` (solo el cifrado, no bloquea ninguna ruta); migración `V10`,
pruebas JUnit, casos de Postman y README.
La persona escribe el código, con pistas, y pide "revisa".
