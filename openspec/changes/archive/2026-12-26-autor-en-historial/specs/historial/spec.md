## ADDED Requirements

### Requirement: Autor de cada cambio
El sistema MUST guardar en cada registro nuevo del historial el nombre del usuario que hizo el cambio.

#### Scenario: Cambio con sesión
- **WHEN** el usuario "laura" asigna un incidente y se consulta su historial
- **THEN** ese registro tiene autor "laura"

#### Scenario: Registro anterior
- **WHEN** se consulta un registro creado antes de este cambio
- **THEN** su autor está vacío
