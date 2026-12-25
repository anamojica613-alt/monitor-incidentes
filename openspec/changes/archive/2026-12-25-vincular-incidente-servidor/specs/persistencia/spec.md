## MODIFIED Requirements

### Requirement: Integridad ante peticiones simultáneas
El sistema MUST impedir dos incidentes sin cerrar con el mismo título y servidor registrado, aunque lleguen a la vez.

#### Scenario: Dos peticiones iguales a la vez
- **WHEN** llegan dos POST iguales al mismo tiempo
- **THEN** uno responde 201 y el otro 409
