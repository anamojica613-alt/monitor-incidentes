# autenticacion Specification

## Purpose

Exigir inicio de sesión con un token JWT para usar la API, sin secretos en el repositorio.

## Requirements

### Requirement: Iniciar sesión
El sistema MUST entregar un token JWT con vencimiento de 1 hora a quien envíe un nombre de usuario y una contraseña correctos.

#### Scenario: Datos correctos
- **WHEN** se envía POST /auth/login con un usuario registrado, aunque el nombre tenga mayúsculas o espacios, y su contraseña
- **THEN** responde 200 con un token

#### Scenario: Datos incorrectos
- **WHEN** el usuario no existe o la contraseña no coincide
- **THEN** responde 401 en formato Problem Details, con el mismo mensaje en ambos casos

#### Scenario: Faltan datos
- **WHEN** el nombre de usuario o la contraseña falta o está en blanco
- **THEN** responde 400 en formato Problem Details

### Requirement: Rutas protegidas
El sistema MUST exigir un token válido en todas las rutas, excepto el inicio de sesión y la documentación.

#### Scenario: Con token
- **WHEN** se envía GET /incidentes con un token vigente
- **THEN** responde 200

#### Scenario: Sin token o con uno no válido
- **WHEN** el token falta, está alterado, vencido o firmado con otra clave
- **THEN** responde 401 en formato Problem Details y no hace ningún cambio

#### Scenario: Documentación
- **WHEN** se abre /swagger-ui.html sin token
- **THEN** se muestra la documentación

### Requirement: Primer administrador
El sistema MUST crear el administrador `admin` al arrancar cuando no exista ningún administrador y haya una contraseña válida configurada.

#### Scenario: Base sin administrador
- **WHEN** la aplicación arranca con ADMIN_PASSWORD y no hay administradores
- **THEN** se puede iniciar sesión como `admin`

#### Scenario: Ya hay un administrador
- **WHEN** la aplicación vuelve a arrancar
- **THEN** no crea otro ni cambia su contraseña

#### Scenario: Sin contraseña configurada
- **WHEN** no hay administradores y falta ADMIN_PASSWORD
- **THEN** la aplicación arranca, avisa en la consola y no crea ninguno

### Requirement: Secretos fuera del repositorio
El sistema MUST leer la clave de firma y la contraseña del primer administrador desde fuera del código.

#### Scenario: Sin clave de firma
- **WHEN** JWT_SECRET falta o tiene menos de 32 bytes
- **THEN** la aplicación no arranca

#### Scenario: Revisar el repositorio
- **WHEN** se revisan los archivos subidos
- **THEN** no aparece ninguna clave ni contraseña real
