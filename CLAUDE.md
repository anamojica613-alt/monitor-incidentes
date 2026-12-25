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
- Java 21, Spring Boot 4.2.1, Maven, Spring Web, Spring Data JPA, H2 (en memoria), Validation.
- En IntelliJ, Maven está configurado como "Bundled (Maven 3)" porque el wrapper falló al sincronizar.
- Puerto 8080. Las pruebas manuales las hago con Postman.
- OpenSpec en PowerShell: `openspec.cmd` (los scripts `.ps1` están bloqueados).
- Repositorio: https://github.com/anamojica613-alt/monitor-incidentes (rama main).

## Estado actual (2026-12-24)
Fases 1 y 2 terminadas y subidas a GitHub, en el paquete `com.anagabriel.monitorincidentes`:
reglas de negocio en `IncidenteService`, DTO `NuevoIncidente`, filtro, búsqueda, páginas,
errores con Problem Details, Swagger y pruebas JUnit.

- Comportamiento actual: `openspec/specs/gestion-incidentes/spec.md`.
- Casos de Postman: `docs/pruebas-postman.md` y la carpeta `postman`. Cada regla nueva agrega su caso.

## Siguiente paso: fase 3
PostgreSQL con relaciones (clientes, servidores, aplicaciones, responsables) e historial de cambios.
Antes, comprobar si PostgreSQL está instalado y crear la propuesta en OpenSpec.

## Después
4. Usuarios, roles y seguridad (JWT).
5. SLA, avisos a Teams e informes.
6. Tablero en Angular.
7. Docker y publicación.

Las pruebas se escriben junto con cada regla.
Una fase termina cuando funciona en Postman, puedo explicar cada archivo, el README está al día
y hay commit y push. Mantén el README al día, incluida la sección "Qué aprendí".
