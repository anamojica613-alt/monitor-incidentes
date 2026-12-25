# ejecucion Specification

## Purpose
Levantar la aplicación junto con su base de datos usando contenedores, sin exponer credenciales.

## Requirements

### Requirement: Arranque con un solo comando
El sistema SHALL poder levantarse junto con su base de datos usando Docker Compose.

#### Scenario: Levantar el proyecto
- **WHEN** se ejecuta `docker compose up --build` con el archivo `.env` creado
- **THEN** la API responde en el puerto 8080 con la base de datos ya migrada

### Requirement: Datos conservados entre contenedores
El sistema SHALL conservar los incidentes al detener y volver a crear los contenedores.

#### Scenario: Volver a levantar
- **WHEN** se ejecuta `docker compose down` y después `docker compose up`
- **THEN** los incidentes creados antes siguen disponibles

### Requirement: Credenciales fuera de la imagen y del repositorio
La contraseña de la base SHALL leerse de una variable de entorno y no SHALL estar escrita en archivos versionados.

#### Scenario: Revisar el repositorio
- **WHEN** se revisan los archivos subidos
- **THEN** no aparece ninguna contraseña
