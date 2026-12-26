# usuarios Specification

## Purpose

Registrar y consultar los usuarios de la API y sus roles, sin exponer contraseñas.

## Requirements

### Requirement: Registrar usuario
El sistema MUST registrar usuarios con nombre de usuario de 50 caracteres como máximo, contraseña de al menos 8 caracteres y 72 bytes como máximo, y un rol ADMINISTRADOR, TECNICO o CONSULTA.

#### Scenario: Datos válidos
- **WHEN** se envía POST /usuarios con nombreUsuario "  Laura  ", una contraseña válida y el rol TECNICO
- **THEN** responde 201 con un id, el nombreUsuario "laura" y el rol TECNICO

#### Scenario: Datos inválidos
- **WHEN** falta un dato, el nombre está en blanco o es demasiado largo, la contraseña no cumple el largo o el rol no existe
- **THEN** responde 400 en formato Problem Details y no crea el usuario

### Requirement: Nombre de usuario único
El sistema MUST rechazar un nombre de usuario repetido, sin distinguir mayúsculas ni espacios al inicio o final, aunque lleguen dos peticiones a la vez.

#### Scenario: Repetido
- **WHEN** existe "laura" y se envía "LAURA"
- **THEN** responde 409 en formato Problem Details y no lo crea

### Requirement: Contraseña protegida
El sistema MUST guardar la contraseña solo como hash BCrypt y MUST NOT devolver la contraseña ni el hash en ninguna respuesta.

#### Scenario: Revisar la base de datos
- **WHEN** se consulta la tabla de usuarios
- **THEN** aparece un hash y no la contraseña escrita

#### Scenario: Revisar las respuestas
- **WHEN** se registra o se lista un usuario
- **THEN** la respuesta no incluye la contraseña ni el hash

### Requirement: Listar usuarios
El sistema MUST devolver los usuarios ordenados por nombre de usuario, con su id y su rol.

#### Scenario: Listado
- **WHEN** se envía GET /usuarios
- **THEN** responde 200 con la lista ordenada

#### Scenario: Sin usuarios
- **WHEN** no hay usuarios registrados
- **THEN** responde 200 con una lista vacía
