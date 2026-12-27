# informes Specification

## Purpose

Consultar en una sola petición un resumen de los incidentes por estado, prioridad y vencimiento.

## Requirements

### Requirement: Resumen de incidentes
El sistema MUST devolver el total de incidentes, los conteos por estado y por prioridad, y el número de vencidos.

#### Scenario: Con incidentes
- **WHEN** se envía GET /informes/resumen
- **THEN** responde 200 con el total, los conteos y los vencidos

#### Scenario: Sin incidentes
- **WHEN** no hay incidentes
- **THEN** responde 200 con todos los conteos en cero

### Requirement: Acceso al resumen
El sistema MUST permitir ver el resumen a cualquier rol con sesión.

#### Scenario: Consulta
- **WHEN** un usuario CONSULTA pide el resumen
- **THEN** responde 200

#### Scenario: Sin token
- **WHEN** se pide el resumen sin token
- **THEN** responde 401
