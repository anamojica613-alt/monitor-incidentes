# Monitor de Incidentes

API REST de portafolio para registrar, asignar y cerrar incidentes de servidores.

## Cómo quiero trabajar
- Responde en español, con pasos cortos.
- Estoy aprendiendo Java y Spring Boot (vengo de .NET). Explica cada cambio para que yo pueda defenderlo en una entrevista.
- Haz un cambio a la vez, pruébalo y luego propón el commit.
- Quiero escribir yo el código: explícame la tarea, dame pistas, y revisa cuando diga "revisa".
- Trabaja con OpenSpec: primero la propuesta, la apruebo y después el código.
- Usa solo datos inventados.

## Entorno
- Windows, IntelliJ IDEA 2025.1, terminal PowerShell.
- Java 21, Spring Boot 4.2.1, Maven, Spring Web, Spring Data JPA, PostgreSQL, Flyway, H2 (en las pruebas), Validation.
- En IntelliJ, Maven está configurado como "Bundled (Maven 3)" porque el wrapper falló al sincronizar.
- Docker Desktop: `docker compose up --build` (la contraseña va en `.env`, que no se sube).
- Puerto 8080. Las pruebas manuales las hago con Postman.
- OpenSpec en PowerShell: `openspec.cmd` (los scripts `.ps1` están bloqueados).
- Repositorio: https://github.com/anamojica613-alt/monitor-incidentes (rama main).

## Estado actual (2026-12-27): versión 1.0
Terminada y subida a GitHub, en el paquete `com.anagabriel.monitorincidentes`:
reglas de negocio en `IncidenteService`, DTO `NuevoIncidente`, filtro, búsqueda, páginas,
errores con Problem Details, Swagger, pruebas JUnit, PostgreSQL con Flyway y Docker Compose.

Después se agregó el registro y la lista de clientes (`ClienteService`, migraciones V3 y V4)
y de sus servidores (`ServidorService`, migraciones V5 y V6).
Cada incidente nuevo apunta a un servidor registrado (`servidorId`, migraciones V7 y V8).
Cada cambio queda en el historial (`GET /incidentes/{id}/historial`, migración V9).
Se pueden registrar y listar usuarios con rol y contraseña en hash BCrypt (`/usuarios`, migración V10).
`POST /auth/login` entrega un JWT y las demás rutas lo exigen; cada rol (`ADMINISTRADOR`, `TECNICO`, `CONSULTA`) tiene sus permisos.
Cada registro nuevo del historial guarda el nombre de quien hizo el cambio (migración V11).
Cada incidente tiene fecha límite según su prioridad y se puede filtrar por vencidos (migración V12).
`GET /informes/resumen` da el total de incidentes, por estado, por prioridad y los vencidos (sin migración nueva).
Se pueden registrar y listar aplicaciones, con un servidor y un responsable (`TECNICO` o `ADMINISTRADOR`) que deben existir, y cada incidente puede indicar opcionalmente a cuál pertenece (`/aplicaciones`, migraciones V13, V14 y V15).
Al crear un incidente de prioridad ALTA se avisa en un canal de Discord (`AVISOS_WEBHOOK_URL`), después del commit y sin bloquear la petición; si falla, el incidente se crea igual y solo queda un registro en el log.
Hay un tablero en Angular en `tablero/` (inicio de sesión, resumen y lista con filtros; solo consulta).

- Comportamiento actual: `openspec/specs/`.
- Casos de Postman: `docs/pruebas-postman.md` y la carpeta `postman`. Cada regla nueva agrega su caso.

## Pendiente
- Publicación en un servidor.

Las pruebas se escriben junto con cada regla.
Una fase termina cuando funciona en Postman, puedo explicar cada archivo, el README está al día
y hay commit y push. Mantén el README al día, incluida la sección "Qué aprendí".
