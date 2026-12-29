## Context
La aplicación ya corre con Docker y lee sus secretos de variables de entorno.

## Goals / Non-Goals
**Goals:** un enlace HTTPS gratuito que se pueda mostrar.
**Non-Goals:** disponibilidad continua, dominio propio, despliegue avanzado y datos reales.

## Decisions
- **Un solo servicio:** el tablero compilado va en `static` de Spring; no hace falta CORS.
- **Render con Docker** para la aplicación y **Neon** para la base: Neon ofrece PostgreSQL 19,
  igual que `compose.yaml`, y la base gratuita de Render caduca.
- **Secretos solo en el panel de Render**, con valores distintos a los locales.
- **La persona crea las cuentas y escribe las contraseñas.**

## Risks / Trade-offs
- El servicio gratuito se duerme tras 15 minutos sin uso y tarda cerca de un minuto en despertar.
- El inicio de sesión no limita intentos: usar una contraseña de administrador larga y única.
- Las condiciones gratuitas pueden cambiar; revisarlas al registrarse.
