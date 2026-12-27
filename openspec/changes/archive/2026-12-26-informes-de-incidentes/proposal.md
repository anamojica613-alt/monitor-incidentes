## Why
Para saber cómo va el trabajo hay que recorrer la lista de incidentes y contar a mano.

## What Changes
- `GET /informes/resumen` devuelve el total de incidentes, cuántos hay por estado y por prioridad,
  y cuántos están vencidos.
- Lo pueden ver los tres roles.
- Sin migraciones. Va después de `tiempos-de-atencion`.

## Capabilities

### New Capabilities
- `informes`: resumen de los incidentes.

### Modified Capabilities

## Impact
DTO, servicio y controlador nuevos, consultas en el repositorio, una regla en `SeguridadConfig`,
pruebas JUnit, caso de Postman y README. La persona escribe el código Java, con pistas, y pide "revisa".
