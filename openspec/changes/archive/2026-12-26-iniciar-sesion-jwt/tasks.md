## 1. Base de seguridad
- [x] 1.1 Dependencias y variables `JWT_SECRET` y `ADMIN_PASSWORD` (también en las pruebas y `compose.yaml`)
- [x] 1.2 Primer administrador al arrancar, con su prueba

## 2. Inicio de sesión
- [x] 2.1 Beans `JwtEncoder` y `JwtDecoder`
- [x] 2.2 `POST /auth/login`: DTO, servicio y controlador

## 3. Protección y pruebas
- [x] 3.1 Reglas de rutas y 401 en Problem Details
- [x] 3.2 Adaptar las pruebas JUnit actuales
- [x] 3.3 Pruebas JUnit de autenticación

## 4. Cierre
- [x] 4.1 Casos de Postman, probados contra PostgreSQL
- [x] 4.2 README (incluida "Qué aprendí") y `CLAUDE.md`
- [x] 4.3 Archivar el cambio, commit y push (con confirmación)
