## MODIFIED Requirements

### Requirement: Asignar y cerrar
El sistema MUST permitir asignar y cerrar incidentes que no estén cerrados, y MUST exigir al cerrar una solución de hasta 255 caracteres.

#### Scenario: Asignar
- **WHEN** se envía PUT /incidentes/{id}/asignar?responsable=Laura
- **THEN** responde 200 con estado ASIGNADO

#### Scenario: Cerrar
- **WHEN** se envía PUT /incidentes/{id}/cerrar?solucion=texto
- **THEN** responde 200 con estado CERRADO

#### Scenario: Solución inválida
- **WHEN** la solución falta, está en blanco o supera 255 caracteres
- **THEN** responde 400 y el incidente no cambia

#### Scenario: Ya cerrado
- **WHEN** se intenta asignar o cerrar un incidente CERRADO
- **THEN** responde 409

#### Scenario: No existe
- **WHEN** el id no existe
- **THEN** responde 404

## ADDED Requirements

### Requirement: Observación al crear
El sistema MUST conservar la observación enviada al crear un incidente, que es opcional.

#### Scenario: Con observación
- **WHEN** se crea un incidente con observacion
- **THEN** la respuesta la incluye

#### Scenario: Sin observación
- **WHEN** se crea un incidente sin observacion
- **THEN** responde 201 con la observación vacía

### Requirement: Consultar un incidente
El sistema MUST devolver un incidente por su id.

#### Scenario: Existe
- **WHEN** se envía GET /incidentes/{id}
- **THEN** responde 200 con el incidente

#### Scenario: No existe
- **WHEN** el id no corresponde a ningún incidente
- **THEN** responde 404
