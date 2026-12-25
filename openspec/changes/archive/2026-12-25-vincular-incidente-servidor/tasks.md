La persona escribe el código, con pistas, y pide "revisa".

## 1. Datos
- [x] 1.1 Migraciones `V7` (columna y llave foránea) y `V8` (índice)
- [x] 1.2 Relación en la entidad `Incidente` y `servidorId` en la respuesta

## 2. Reglas y pruebas
- [x] 2.1 `NuevoIncidente` con `servidorId`; el servicio busca el servidor (400 si no existe)
- [x] 2.2 Duplicado por título y servidor registrado (409)
- [x] 2.3 Actualizar las pruebas JUnit y agregar los casos nuevos

## 3. Cierre
- [x] 3.1 Actualizar la colección de Postman y probar contra PostgreSQL, con datos anteriores
- [x] 3.2 README (incluida "Qué aprendí") y `CLAUDE.md`
- [x] 3.3 Archivar el cambio, commit y push
