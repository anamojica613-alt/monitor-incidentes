# publicacion Specification

## Purpose

Dejar la aplicación disponible en un enlace público sin subir secretos al repositorio.

## Requirements

### Requirement: Aplicación publicada
El sistema MUST servir la API y el tablero por HTTPS desde la misma dirección.

#### Scenario: Abrir el enlace
- **WHEN** se abre la dirección pública
- **THEN** se muestra el inicio de sesión sin pedir token para cargar la página

#### Scenario: API protegida
- **WHEN** se pide GET /incidentes sin token
- **THEN** responde 401

### Requirement: Secretos fuera del repositorio
El sistema MUST leer contraseñas, claves y conexión desde variables de entorno.

#### Scenario: Repositorio público
- **WHEN** se revisa el repositorio
- **THEN** no contiene ningún valor secreto
