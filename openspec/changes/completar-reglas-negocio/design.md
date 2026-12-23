## Context
El controlador contiene las reglas y recibe la entidad JPA como cuerpo de la petición.

## Goals / Non-Goals
**Goals:** reglas completas, probadas y en una capa de servicio.
**Non-Goals:** Las fases 3 a 7 (PostgreSQL, JWT, SLA, Angular, Docker), comentarios, reabrir y escalar.

## Decisions
- **DTO de entrada** (`record` con título y servidor): el cliente no puede enviar `id`, estado ni fechas.
  Alternativa descartada: anotar la entidad para ignorar campos.
- **Capa de servicio** con `@Transactional`: el controlador solo recibe peticiones.
- **Duplicado:** mismo título y servidor, sin distinguir mayúsculas ni espacios al inicio o final.
- **Fechas** con `Instant` (UTC).
- **Errores** con `ProblemDetail`, el formato estándar que ya trae Spring.

- **Búsqueda** con `q`: texto contenido en el título o el servidor, sin distinguir mayúsculas.
- **Páginas** con `pagina` (desde 0) y `tamano` (20 por defecto, máximo 100), ordenadas por id.
  El cuerpo sigue siendo una lista y el total va en la cabecera `X-Total-Count`.
  Alternativa descartada: devolver un objeto de página, porque cambiaría la respuesta actual.
- **Swagger** con springdoc-openapi, en una versión compatible con Spring Boot 4.

## Risks / Trade-offs
- Dos peticiones simultáneas podrían crear un duplicado. Se acepta por ahora; con PostgreSQL
  se puede reforzar con un índice único.
