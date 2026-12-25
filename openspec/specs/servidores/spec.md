# servidores Specification

## Purpose

Registrar y consultar los servidores de cada cliente.

## Requirements

### Requirement: Registrar servidor
El sistema MUST registrar servidores con un nombre obligatorio de 100 caracteres como máximo, sin espacios al inicio ni al final, y con el id de un cliente existente.

#### Scenario: Datos válidos
- **WHEN** se envía POST /servidores con el nombre "  srv-web-01  " y el clienteId de un cliente registrado
- **THEN** responde 201 con id, nombre "srv-web-01", clienteId y el nombre del cliente

#### Scenario: Datos inválidos
- **WHEN** falta el nombre o el clienteId, o el nombre está en blanco o supera los 100 caracteres
- **THEN** responde 400 en formato Problem Details

#### Scenario: Cliente que no existe
- **WHEN** el clienteId no corresponde a ningún cliente
- **THEN** responde 400 en formato Problem Details y no crea el servidor

### Requirement: Nombre de servidor único por cliente
El sistema MUST rechazar un servidor con el mismo nombre que otro del mismo cliente, sin distinguir mayúsculas ni espacios al inicio o final, aunque lleguen dos peticiones a la vez.

#### Scenario: Repetido en el mismo cliente
- **WHEN** un cliente ya tiene "srv-web-01" y se envía "SRV-WEB-01" para ese cliente
- **THEN** responde 409 en formato Problem Details y no lo crea

#### Scenario: Mismo nombre en otro cliente
- **WHEN** otro cliente registra "srv-web-01"
- **THEN** responde 201

### Requirement: Listar servidores
El sistema MUST devolver todos los servidores ordenados por nombre, cada uno con el id y el nombre de su cliente.

#### Scenario: Listado
- **WHEN** se envía GET /servidores
- **THEN** responde 200 con la lista ordenada por nombre

#### Scenario: Sin servidores
- **WHEN** no hay servidores registrados
- **THEN** responde 200 con una lista vacía
