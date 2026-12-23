# Monitor de Incidentes

API REST para registrar, asignar y cerrar incidentes de servidores.

**Tecnologías:** Java 21, Spring Boot, Spring Data JPA, H2, Maven.

## Rutas
- GET /incidentes : lista los incidentes
- POST /incidentes : crea un incidente
- PUT /incidentes/{id}/asignar?responsable=nombre : lo asigna
- PUT /incidentes/{id}/cerrar : lo cierra (responde 409 si ya está cerrado)

## Qué aprendí
- El puerto 8080 queda ocupado si ejecuto la aplicación dos veces.
- El Maven del proyecto no era compatible con mi IntelliJ; usé el incluido (Bundled).
- En Java no se puede poner guion en el nombre de un paquete.

## Próximos pasos
PostgreSQL, pruebas con JUnit y Docker.