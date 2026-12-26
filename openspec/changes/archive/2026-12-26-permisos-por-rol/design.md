## Context
El token ya incluye el claim `rol`, pero ninguna regla lo usa.

## Goals / Non-Goals
**Goals:** limitar cada ruta según el rol.
**Non-Goals:** varios roles por usuario, permisos configurables y permisos por cliente o incidente.

## Decisions
- **Reglas en `SecurityFilterChain`**, por método y ruta: se leen todas en un solo sitio.
  Alternativa descartada: `@PreAuthorize` en cada método, que las reparte por el código.
- **`JwtAuthenticationConverter`** convierte el claim `rol` en la autoridad `ROLE_<rol>`.
- **Lo que no esté en la tabla queda solo para ADMINISTRADOR**, para que una ruta nueva no nazca abierta.
- **403 en Problem Details** con un `AccessDeniedHandler`, como el 401.
- **Pruebas:** las actuales usan `@WithMockUser(roles = "ADMINISTRADOR")`; los permisos se prueban aparte con los tres roles.

## Risks / Trade-offs
- El rol viaja en el token: un cambio de rol se nota cuando el token vence.
