# gestion-incidentes Specification

## Purpose
Registrar, asignar y cerrar incidentes de servidores mediante una API REST.

## Requirements

### Requirement: Crear incidente
El sistema MUST crear incidentes en estado ABIERTO y sin responsable, y MUST exigir título y servidor.

#### Scenario: Datos válidos
- **WHEN** se envía POST /incidentes con título y servidor
- **THEN** responde 201 con el incidente en estado ABIERTO

#### Scenario: Falta un dato
- **WHEN** el título o el servidor están vacíos
- **THEN** responde 400

### Requirement: Prioridad automática
El sistema MUST calcular la prioridad según el título, sin distinguir mayúsculas.

#### Scenario: Servidor caído
- **WHEN** el título contiene "caido" o "caído"
- **THEN** la prioridad es ALTA

#### Scenario: Disco o memoria
- **WHEN** el título contiene "disco" o "memoria" y no indica caída
- **THEN** la prioridad es MEDIA

#### Scenario: Otro título
- **WHEN** el título no contiene esas palabras
- **THEN** la prioridad es BAJA

### Requirement: Listar incidentes
El sistema MUST devolver todos los incidentes.

#### Scenario: Listado
- **WHEN** se envía GET /incidentes
- **THEN** responde 200 con la lista

### Requirement: Asignar y cerrar
El sistema MUST permitir asignar y cerrar incidentes que no estén cerrados.

#### Scenario: Asignar
- **WHEN** se envía PUT /incidentes/{id}/asignar?responsable=Laura
- **THEN** responde 200 con estado ASIGNADO

#### Scenario: Cerrar
- **WHEN** se envía PUT /incidentes/{id}/cerrar
- **THEN** responde 200 con estado CERRADO

#### Scenario: Ya cerrado
- **WHEN** se intenta asignar o cerrar un incidente CERRADO
- **THEN** responde 409

#### Scenario: No existe
- **WHEN** el id no existe
- **THEN** responde 404
