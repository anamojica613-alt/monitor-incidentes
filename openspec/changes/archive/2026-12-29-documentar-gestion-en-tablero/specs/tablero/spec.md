## ADDED Requirements

### Requirement: Gestión de incidentes
El tablero MUST permitir ver el detalle con su historial a cualquier sesión, y crear, asignar y cerrar solo a ADMINISTRADOR y TECNICO.

#### Scenario: Técnico gestiona
- **WHEN** un TECNICO abre un incidente sin cerrar
- **THEN** puede asignarlo y cerrarlo escribiendo la solución

#### Scenario: Consulta
- **WHEN** un CONSULTA usa el tablero
- **THEN** no ve las acciones de crear, asignar ni cerrar

#### Scenario: Recargar el detalle
- **WHEN** se recarga /incidente/{id}
- **THEN** se vuelve a mostrar la página

### Requirement: Avisos de vencimiento
El tablero MUST mostrar el consumo del plazo de cada incidente y avisar de los vencidos o por vencer.

#### Scenario: Por vencer
- **WHEN** un incidente sin cerrar consumió al menos el 75% de su plazo
- **THEN** aparece en las notificaciones
