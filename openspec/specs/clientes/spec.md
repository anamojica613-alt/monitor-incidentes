# clientes Specification

## Purpose

Registrar y consultar los clientes dueños de los servidores.

## Requirements

### Requirement: Registrar cliente
El sistema MUST registrar clientes con un nombre obligatorio de 100 caracteres como máximo, sin espacios al inicio ni al final.

#### Scenario: Datos válidos
- **WHEN** se envía POST /clientes con el nombre "  Comercial Andina  "
- **THEN** responde 201 con un id y el nombre "Comercial Andina"

#### Scenario: Nombre inválido
- **WHEN** el nombre falta, está en blanco o supera los 100 caracteres
- **THEN** responde 400 en formato Problem Details

#### Scenario: Id enviado
- **WHEN** el cuerpo incluye el id de otro cliente
- **THEN** crea uno nuevo y el anterior no cambia

### Requirement: Nombre de cliente único
El sistema MUST rechazar un cliente con el mismo nombre que otro, sin distinguir mayúsculas ni espacios al inicio o final, aunque lleguen dos peticiones a la vez.

#### Scenario: Nombre repetido
- **WHEN** existe "Comercial Andina" y se envía "comercial andina"
- **THEN** responde 409 en formato Problem Details y no lo crea

#### Scenario: Peticiones simultáneas
- **WHEN** llegan dos POST /clientes iguales al mismo tiempo
- **THEN** uno responde 201 y el otro 409

### Requirement: Listar clientes
El sistema MUST devolver todos los clientes ordenados por nombre.

#### Scenario: Listado
- **WHEN** se envía GET /clientes
- **THEN** responde 200 con la lista ordenada por nombre

#### Scenario: Sin clientes
- **WHEN** no hay clientes registrados
- **THEN** responde 200 con una lista vacía
