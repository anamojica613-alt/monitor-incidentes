## Context
La API no tiene usuarios ni seguridad. Este es el primer cambio de la fase; el patrón de capas
es el mismo de clientes.

## Goals / Non-Goals
**Goals:** guardar usuarios con un rol y una contraseña irrecuperable.
**Non-Goals:** iniciar sesión, JWT, proteger rutas, editar, borrar o desactivar usuarios y
cambiar contraseñas.

## Decisions
- **`V10__crear_tabla_usuario.sql`** (`db/migration`): `id`, `nombre_usuario varchar(50)`
  obligatorio y único, `contrasena_hash varchar(100)` obligatorio y `rol varchar(20)`
  obligatorio. La tabla se llama `usuario` porque `user` es palabra reservada.
- **El nombre de usuario se guarda en minúsculas y sin espacios en los extremos.** Así basta un
  `unique` normal y no hace falta una segunda migración solo para PostgreSQL, como en clientes.
- **Rol como enum** (`ADMINISTRADOR`, `TECNICO`, `CONSULTA`), un rol por usuario, guardado como
  texto. Alternativa descartada: tablas `rol` y `usuario_rol`, que no aportan con tres roles fijos.
- **BCrypt con `spring-security-crypto`.** Es lento a propósito y agrega una sal distinta a cada
  hash. Alternativa descartada por ahora: `spring-boot-starter-security`, que protege todas las
  rutas apenas se agrega; entra en `iniciar-sesion-jwt`.
- **Contraseña de 8 a 72 caracteres.** BCrypt solo admite 72 bytes; como una tilde o una `ñ`
  ocupan 2, el límite también se comprueba en bytes para responder 400 y no 500.
- **Dos DTO `record`**: `NuevoUsuario` (entrada) y `UsuarioRespuesta` (salida, sin contraseña
  ni hash). La entidad nunca se devuelve.

## Risks / Trade-offs
- `POST /usuarios` queda abierto, incluso para crear un administrador, hasta los cambios 2 y 3.
  Es aceptable porque la API no está publicada.
