# Monitor de Incidentes

API REST para registrar, asignar y cerrar incidentes de servidores.

**Tecnologías:** Java 21, Spring Boot, Spring Data JPA, H2, Maven.

## Rutas
- GET /incidentes : lista los incidentes
- GET /incidentes?pagina=0&tamano=20 : divide la lista (tamaño máximo 100); la cabecera X-Total-Count indica el total
- GET /incidentes?estado=ABIERTO : filtra por estado (ABIERTO, ASIGNADO o CERRADO)
- GET /incidentes?q=disco : busca en el título y el servidor; se puede combinar con estado
- POST /incidentes : crea un incidente
- PUT /incidentes/{id}/asignar?responsable=nombre : lo asigna
- PUT /incidentes/{id}/cerrar : lo cierra (responde 409 si ya está cerrado)
- Asignar con un responsable vacío o en blanco responde 400
- Los errores usan el formato Problem Details, con `status` y `detail`
- Documentación interactiva (Swagger): http://localhost:8080/swagger-ui.html

## Fechas
Cada incidente guarda `fechaCreacion` y, al cerrarse, `fechaCierre`. Se guardan en UTC.

## Duplicados
No se puede crear otro incidente sin cerrar con el mismo título y servidor (409). No importan las mayúsculas ni los espacios al inicio o final.

## Prioridad automática
Se calcula al crear el incidente, según el título:
- "caido" o "caído": ALTA
- "disco" o "memoria": MEDIA
- cualquier otro: BAJA

## Pruebas
En IntelliJ: clic derecho en `src/test/java` y "Run All Tests".
Hay pruebas unitarias (la regla de prioridad) y de integración (las rutas, con H2).

## Pruebas en Postman
Los casos, clasificados por categoría, están en [docs/pruebas-postman.md](docs/pruebas-postman.md).

## Qué aprendí
- El puerto 8080 queda ocupado si ejecuto la aplicación dos veces.
- El Maven del proyecto no era compatible con mi IntelliJ; usé el incluido (Bundled).
- En Java no se puede poner guion en el nombre de un paquete.
- Un enum de Java puede tener métodos; así la regla de prioridad vive junto a sus valores.
- Recibir la entidad en un POST permitía enviar un `id` y sobrescribir otro incidente; un DTO (`record`) limita lo que el cliente puede enviar.
- Spring Data crea la consulta a partir del nombre del método del repositorio.
- `Instant` representa un momento exacto en UTC, sin depender de la zona horaria del equipo.
- MockMvc prueba las rutas sin abrir un puerto.

## Próximos pasos
PostgreSQL, pruebas con JUnit y Docker.