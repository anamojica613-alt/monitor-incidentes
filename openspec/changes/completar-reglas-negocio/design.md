## Context
El controlador contiene las reglas y recibe la entidad JPA como cuerpo de la petición.

## Goals / Non-Goals
**Goals:** reglas completas, probadas y en una capa de servicio.
**Non-Goals:** PostgreSQL, Docker, JWT y Angular (cambios posteriores).

## Decisions
- **DTO de entrada** (`record` con título y servidor): el cliente no puede enviar `id`, estado ni fechas.
  Alternativa descartada: anotar la entidad para ignorar campos.
- **Capa de servicio** con `@Transactional`: el controlador solo recibe peticiones.
- **Duplicado:** mismo título y servidor, sin distinguir mayúsculas ni espacios al inicio o final.
- **Fechas** con `Instant` (UTC).
- **Errores** con `ProblemDetail`, el formato estándar que ya trae Spring.

## Risks / Trade-offs
- Dos peticiones simultáneas podrían crear un duplicado. Se acepta por ahora; con PostgreSQL
  se puede reforzar con un índice único.
