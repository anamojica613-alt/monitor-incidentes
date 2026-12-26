## Context
Existen usuarios con rol y hash BCrypt (`usuario`, `V10`) y un bean `PasswordEncoder`.

## Goals / Non-Goals
**Goals:** que solo quien inicia sesión pueda usar la API.
**Non-Goals:** permisos por rol, renovar o revocar tokens, cerrar sesión, bloquear tras varios
intentos y cambiar contraseñas.

## Decisions
- **Spring Security como servidor de recursos.** Trae la lectura y validación del token; no se
  escribe un filtro propio, que es donde suelen aparecer los errores de seguridad.
- **JWT firmado con HS256** (`JwtEncoder` y `JwtDecoder`). Una sola aplicación firma y valida, así
  que basta una clave compartida. Alternativa descartada: RSA, útil cuando validan otros servicios.
- **Contenido del token:** `sub` (nombre de usuario), `rol`, emisión y vencimiento (1 hora). El
  contenido se puede leer, así que no lleva nada secreto.
- **Sin sesiones y sin CSRF.** El token viaja en la cabecera `Authorization`, no en una cookie.
- **Rutas libres:** `POST /auth/login`, `/swagger-ui.html`, `/swagger-ui/**` y `/v3/api-docs/**`.
  Todo lo demás exige token.
- **401 en Problem Details**, igual que el resto de errores.
- **Un solo mensaje de error al iniciar sesión**, para no revelar qué usuarios existen. El nombre
  se normaliza como al registrarlo.
- **`JWT_SECRET` obligatoria, de 32 bytes o más.** Sin ella la aplicación no arranca: es preferible
  a usar una clave por defecto que esté publicada en el repositorio.
- **Primer administrador:** se crea al arrancar solo si no hay ningún `ADMINISTRADOR`, con
  `ADMIN_PASSWORD` y las mismas reglas de contraseña. Si falta la variable, o `admin` ya existe con
  otro rol, se avisa en la consola y no se crea. Alternativa descartada: insertarlo con una
  migración, que dejaría un hash en el repositorio.
- **Pruebas:** las actuales usan `@WithMockUser`; el inicio de sesión y el token se prueban aparte.
  La clave de prueba se genera al azar (`${random.uuid}`, leída una sola vez).
- **Postman:** una petición inicial inicia sesión y guarda el token para toda la colección. La
  contraseña se escribe a mano en una variable que se sube vacía.

## Risks / Trade-offs
- Hasta `permisos-por-rol`, cualquier usuario con sesión puede hacer todo, incluso crear un
  administrador.
- Un token robado sirve hasta que vence.
- Sin HTTPS, la contraseña y el token viajan legibles; se resuelve al publicar.
