# tiempos-de-atencion Specification

## Purpose

Fijar un plazo a cada incidente según su prioridad y saber cuáles se pasaron de él.

## Requirements

### Requirement: Fecha límite
El sistema MUST asignar a cada incidente nuevo una fecha límite según su prioridad: 4 horas para ALTA, 24 para MEDIA y 72 para BAJA, contadas desde su creación.

#### Scenario: Incidente de prioridad alta
- **WHEN** se crea un incidente de prioridad ALTA
- **THEN** su fechaLimite es la fecha de creación más 4 horas

### Requirement: Incidentes vencidos
El sistema MUST indicar como vencido el incidente sin cerrar cuya fecha límite ya pasó, o el que se cerró después de ella.

#### Scenario: Abierto fuera de plazo
- **WHEN** un incidente sin cerrar supera su fecha límite
- **THEN** su campo vencido es verdadero

#### Scenario: Cerrado a tiempo
- **WHEN** un incidente se cerró antes de su fecha límite
- **THEN** su campo vencido es falso aunque pase el tiempo

#### Scenario: Incidente anterior
- **WHEN** un incidente no tiene fecha límite
- **THEN** su campo vencido es falso

### Requirement: Filtro de vencidos
El sistema MUST permitir listar solo los incidentes vencidos, combinable con los demás filtros.

#### Scenario: Solo vencidos
- **WHEN** se envía GET /incidentes?vencidos=true
- **THEN** devuelve solo los vencidos y X-Total-Count cuenta solo esos
