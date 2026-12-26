# permisos Specification

## Purpose

Limitar qué puede hacer cada rol de usuario (administrador, técnico y consulta) en la API.

## Requirements

### Requirement: Permisos por rol
El sistema MUST permitir consultar incidentes, historial, clientes y servidores a todos los roles, crear, asignar y cerrar incidentes solo a ADMINISTRADOR y TECNICO, y registrar clientes y servidores solo a ADMINISTRADOR.

#### Scenario: Consulta intenta crear un incidente
- **WHEN** un usuario CONSULTA envía POST /incidentes
- **THEN** responde 403 y no lo crea

#### Scenario: Técnico gestiona un incidente
- **WHEN** un usuario TECNICO crea, asigna o cierra un incidente
- **THEN** la petición funciona

#### Scenario: Técnico intenta registrar un cliente
- **WHEN** un usuario TECNICO envía POST /clientes o POST /servidores
- **THEN** responde 403 y no lo crea

#### Scenario: Consulta lee
- **WHEN** un usuario CONSULTA envía GET /incidentes
- **THEN** responde 200

### Requirement: Usuarios solo para administradores
El sistema MUST permitir registrar y listar usuarios solo a ADMINISTRADOR.

#### Scenario: Otro rol
- **WHEN** un usuario TECNICO o CONSULTA usa /usuarios
- **THEN** responde 403

#### Scenario: Administrador
- **WHEN** un usuario ADMINISTRADOR usa /usuarios
- **THEN** la petición funciona

### Requirement: Rechazo uniforme
El sistema MUST responder 403 en formato Problem Details cuando hay sesión pero falta permiso.

#### Scenario: Sin permiso
- **WHEN** se rechaza una petición por el rol
- **THEN** el cuerpo incluye status 403 y detail

#### Scenario: Sin token
- **WHEN** la petición no tiene token
- **THEN** responde 401 y no 403
