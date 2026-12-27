## Why
Un incidente grave puede pasar un rato sin que nadie mire la lista.

## What Changes
- Al crear un incidente de prioridad ALTA, se envía un aviso a un canal de Discord.
- La dirección del webhook llega en `AVISOS_WEBHOOK_URL`. Si está vacía, no se envía nada.
- Si el aviso falla, el incidente se crea igual y queda un registro en la consola.
- Sin migraciones. Va después de `aplicaciones-y-responsables`.

## Capabilities

### New Capabilities
- `avisos`: aviso a Discord de los incidentes graves.

### Modified Capabilities

## Impact
Dependencia `spring-boot-starter-restclient`, un evento, un componente de aviso, configuración,
`compose.yaml`, pruebas y README.
