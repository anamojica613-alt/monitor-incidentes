# persistencia Specification

## Purpose
Conservar los incidentes de forma permanente e íntegra, incluso ante reinicios de la aplicación y peticiones simultáneas.

## Requirements

### Requirement: Datos conservados
El sistema MUST conservar los incidentes cuando la aplicación se reinicia.

#### Scenario: Reinicio
- **WHEN** se crea un incidente y se reinicia la aplicación
- **THEN** GET /incidentes lo sigue devolviendo

### Requirement: Integridad ante peticiones simultáneas
El sistema MUST impedir dos incidentes sin cerrar con el mismo título y servidor registrado, aunque lleguen a la vez.

#### Scenario: Dos peticiones iguales a la vez
- **WHEN** llegan dos POST iguales al mismo tiempo
- **THEN** uno responde 201 y el otro 409

### Requirement: Credenciales fuera del repositorio
El sistema MUST leer la contraseña de la base de datos desde fuera del código.

#### Scenario: Configuración
- **WHEN** se revisa el repositorio
- **THEN** no aparece ninguna contraseña
