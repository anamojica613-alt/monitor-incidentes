# avisos Specification

## Purpose

Avisar en un canal de Discord cuando se crea un incidente de prioridad ALTA, sin afectar a la API.

## Requirements

### Requirement: Aviso de incidentes graves
El sistema MUST enviar un aviso a Discord después de guardar un incidente de prioridad ALTA, cuando haya un webhook configurado.

#### Scenario: Prioridad alta
- **WHEN** se crea un incidente ALTA
- **THEN** se envía un aviso con título, prioridad, servidor y cliente

#### Scenario: Otra prioridad
- **WHEN** se crea un incidente MEDIA o BAJA
- **THEN** no se envía nada

#### Scenario: Sin webhook
- **WHEN** AVISOS_WEBHOOK_URL está vacía
- **THEN** la aplicación funciona y no envía nada

### Requirement: Fallos sin efecto
El sistema MUST crear el incidente aunque el aviso falle, y MUST NOT escribir la dirección del webhook en los registros.

#### Scenario: Discord no responde
- **WHEN** el envío falla
- **THEN** la petición responde 201 y el fallo queda registrado sin la dirección
