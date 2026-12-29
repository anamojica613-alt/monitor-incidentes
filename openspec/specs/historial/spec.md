# historial Specification

## Purpose

Conservar y consultar los cambios de cada incidente.

## Requirements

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

### Requirement: Consultar el historial
El sistema MUST devolver el historial de un incidente del cambio más antiguo al más reciente.

#### Scenario: Consulta
- **WHEN** se envía GET /incidentes/{id}/historial
- **THEN** responde 200 con la acción, el detalle y la fecha de cada registro, en orden

#### Scenario: Incidente anterior al historial
- **WHEN** el incidente existe pero no tiene registros
- **THEN** responde 200 con una lista vacía

#### Scenario: No existe
- **WHEN** el id no corresponde a ningún incidente
- **THEN** responde 404 en formato Problem Details

### Requirement: Autor de cada cambio
El sistema MUST guardar en cada registro nuevo del historial el nombre del usuario que hizo el cambio.

#### Scenario: Cambio con sesión
- **WHEN** el usuario "laura" asigna un incidente y se consulta su historial
- **THEN** ese registro tiene autor "laura"

#### Scenario: Registro anterior
- **WHEN** se consulta un registro creado antes de este cambio
- **THEN** su autor está vacío
