## Why
Ya hay usuarios, pero la API sigue abierta: cualquiera puede leer, crear y cerrar incidentes sin
identificarse. Con este cambio, para usar la API primero hay que iniciar sesión.

## What Changes
- `POST /auth/login` recibe nombre de usuario y contraseña y devuelve un token JWT de 1 hora.
- **BREAKING** Las demás rutas exigen ese token y responden 401 sin él. Solo quedan libres el
  inicio de sesión y la documentación Swagger.
- Si no hay ningún administrador, se crea `admin` al arrancar, con la contraseña de una variable
  de entorno.
- La clave que firma los tokens también llega por variable de entorno.
- Sin migraciones: no cambia la base de datos.

Qué puede hacer cada rol llega en `permisos-por-rol`.

## Capabilities

### New Capabilities
- `autenticacion`: inicio de sesión, token, rutas protegidas y primer administrador.

### Modified Capabilities

## Impact
- Dependencias: `spring-boot-starter-security-oauth2-resource-server` y, para pruebas,
  `spring-boot-starter-security-test`.
- Configuración: variables `JWT_SECRET` y `ADMIN_PASSWORD` en IntelliJ, `.env` y `compose.yaml`.
- Las pruebas JUnit actuales y la colección de Postman necesitan identificarse.
- README, `CLAUDE.md` y casos de Postman.

La persona escribe el código Java, con pistas, y pide "revisa".
