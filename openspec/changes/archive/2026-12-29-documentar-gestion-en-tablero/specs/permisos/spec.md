## REMOVED Requirements

### Requirement: Usuarios solo para administradores
**Reason**: `TECNICO` necesita la lista de usuarios para asignar incidentes.
**Migration**: La reemplaza "Acceso a los usuarios".

## ADDED Requirements

### Requirement: Acceso a los usuarios
El sistema MUST permitir listar usuarios a ADMINISTRADOR y TECNICO, y registrarlos solo a ADMINISTRADOR.

#### Scenario: Técnico lista
- **WHEN** un usuario TECNICO envía GET /usuarios
- **THEN** responde 200 sin contraseñas

#### Scenario: Consulta
- **WHEN** un usuario CONSULTA usa /usuarios
- **THEN** responde 403

#### Scenario: Técnico intenta registrar
- **WHEN** un usuario TECNICO envía POST /usuarios
- **THEN** responde 403

#### Scenario: Administrador
- **WHEN** un usuario ADMINISTRADOR usa /usuarios
- **THEN** la petición funciona
