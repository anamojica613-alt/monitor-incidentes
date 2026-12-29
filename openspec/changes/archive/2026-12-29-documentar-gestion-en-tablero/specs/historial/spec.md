## MODIFIED Requirements

### Requirement: Registrar cada cambio
El sistema MUST guardar un registro con la acción y la fecha cada vez que un incidente se crea, se asigna o se cierra.

#### Scenario: Al crear
- **WHEN** se crea un incidente
- **THEN** su historial tiene un registro CREADO sin detalle

#### Scenario: Al asignar y reasignar
- **WHEN** se asigna a "Laura" y después a "Camila"
- **THEN** el historial conserva dos registros ASIGNADO, con "Laura" y "Camila" como detalle

#### Scenario: Al cerrar
- **WHEN** se cierra el incidente con una solución
- **THEN** el historial agrega un registro CERRADO con la solución como detalle

#### Scenario: Operación rechazada
- **WHEN** una petición responde 400, 404 o 409
- **THEN** no se agrega ningún registro
