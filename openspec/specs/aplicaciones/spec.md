# aplicaciones Specification

## Purpose

Registrar las aplicaciones de cada servidor con su responsable y vincularlas a los incidentes.

## Requirements

### Requirement: Registrar aplicación
El sistema MUST registrar aplicaciones con un nombre de 100 caracteres como máximo, un servidor existente y un responsable con rol ADMINISTRADOR o TECNICO, y solo a petición de un ADMINISTRADOR.

#### Scenario: Datos válidos
- **WHEN** un administrador envía POST /aplicaciones con datos válidos
- **THEN** responde 201 con la aplicación, su servidor y el nombre del responsable

#### Scenario: Datos inválidos
- **WHEN** falta un dato, el servidor o el responsable no existe o el responsable es CONSULTA
- **THEN** responde 400

#### Scenario: Repetida en el servidor
- **WHEN** el servidor ya tiene una aplicación con ese nombre
- **THEN** responde 409

#### Scenario: Otro rol
- **WHEN** un TECNICO o CONSULTA envía POST /aplicaciones
- **THEN** responde 403

### Requirement: Listar aplicaciones
El sistema MUST devolver las aplicaciones ordenadas por nombre a cualquier rol con sesión.

#### Scenario: Listado
- **WHEN** se envía GET /aplicaciones
- **THEN** responde 200 con la lista

### Requirement: Incidente de una aplicación
El sistema MUST permitir indicar al crear un incidente una aplicación opcional del mismo servidor.

#### Scenario: Aplicación del servidor
- **WHEN** se crea un incidente con aplicacionId de ese servidor
- **THEN** el incidente la incluye

#### Scenario: Aplicación de otro servidor o inexistente
- **WHEN** el aplicacionId no es de ese servidor
- **THEN** responde 400 y no crea el incidente

#### Scenario: Sin aplicación
- **WHEN** se crea un incidente sin aplicacionId
- **THEN** funciona como antes
