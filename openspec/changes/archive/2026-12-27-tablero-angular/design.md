## Context
La API entrega un JWT en `POST /auth/login` y ya tiene `GET /incidentes` y `GET /informes/resumen`.

## Goals / Non-Goals
**Goals:** ver el estado de los incidentes desde el navegador y aprender lo básico de Angular.
**Non-Goals:** crear, asignar o cerrar incidentes; administrar usuarios; diseño elaborado.

## Decisions
- **Misma carpeta del repositorio**, para tener un solo portafolio.
- **Componentes standalone, `HttpClient` y formularios reactivos**, sin librerías de estado.
- **Un interceptor añade el token** y ante un 401 vuelve al inicio de sesión.
- **Un guard protege las pantallas.** La seguridad real sigue en la API.
- **Token en `sessionStorage`:** se borra al cerrar la pestaña. Un script inyectado podría leerlo;
  una cookie `HttpOnly` lo evitaría, pero exige cambiar la API.
- **Proxy de desarrollo** en vez de CORS: en producción se sirve desde el mismo origen.

## Risks / Trade-offs
- Angular es nuevo para la persona: se avanza pantalla por pantalla.
