## MODIFIED Requirements

### Requirement: Crear incidente
El sistema MUST crear incidentes en estado ABIERTO y sin responsable, y MUST exigir título y el id de un servidor registrado.

#### Scenario: Datos válidos
- **WHEN** se envía POST /incidentes con título y el servidorId de un servidor registrado
- **THEN** responde 201 con el incidente en estado ABIERTO, su servidorId y el nombre del servidor

#### Scenario: Falta un dato
- **WHEN** el título está vacío o falta el servidorId
- **THEN** responde 400

#### Scenario: Servidor que no existe
- **WHEN** el servidorId no corresponde a ningún servidor
- **THEN** responde 400 y no crea el incidente

### Requirement: Sin duplicados abiertos
El sistema MUST rechazar un incidente con el mismo título y el mismo servidor registrado que otro sin cerrar,
sin distinguir mayúsculas ni espacios al inicio o final del título.

#### Scenario: Repetido
- **WHEN** existe un incidente ABIERTO o ASIGNADO igual
- **THEN** responde 409 y no lo crea

#### Scenario: El anterior está cerrado
- **WHEN** el incidente igual está CERRADO
- **THEN** responde 201

#### Scenario: Servidores con el mismo nombre
- **WHEN** el título coincide pero el servidor es de otro cliente, aunque se llame igual
- **THEN** responde 201

## ADDED Requirements

### Requirement: Incidentes anteriores al vínculo
El sistema MUST conservar los incidentes creados antes del vínculo, con el nombre del servidor y sin servidorId.

#### Scenario: Consultar un incidente anterior
- **WHEN** se envía GET /incidentes
- **THEN** el incidente anterior aparece con su nombre de servidor y servidorId vacío

#### Scenario: Cerrar un incidente anterior
- **WHEN** se asigna o se cierra un incidente sin servidorId
- **THEN** funciona igual que antes
