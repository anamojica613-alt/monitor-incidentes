## Context
`IncidenteService.crear` es transaccional. Discord recibe mensajes por un webhook de canal.

## Goals / Non-Goals
**Goals:** avisar de los incidentes graves sin que un fallo externo afecte a la API.
**Non-Goals:** reintentos, avisos de vencidos, otros canales y configurar el canal desde la API.

## Decisions
- **El servicio publica un evento** y un componente lo atiende con
  `@TransactionalEventListener` (después del commit): no se avisa de algo que no se guardó.
- **`@Async`** para que la petición no espere a Discord.
- **`RestClient` con tiempos de espera cortos**; los errores se capturan y se registran.
- **Variable `AVISOS_WEBHOOK_URL`, propiedad `avisos.webhook-url`.** Si está vacía, no se envía nada.
- **Mensaje de texto** en `content`: título, prioridad, servidor y cliente. Sin datos de usuarios.
- **`allowed_mentions` vacío**, para que un título con `@everyone` no notifique a todo el canal. El
  cuerpo exacto que se envía:
  ```json
  {"content": "texto del aviso", "allowed_mentions": {"parse": []}}
  ```
- **Se recorta a 2000 caracteres**, el máximo que admite Discord.
- **Discord responde 204** cuando recibe el aviso; la simulación con `MockRestServiceServer` debe
  esperar ese código, no un 200.
- **La URL del webhook es un secreto:** va en variable de entorno y no se escribe en los logs. Se
  crea desde los ajustes de un canal de Discord (Integraciones → Webhooks → Nuevo webhook) y se
  pega solo en `.env`, nunca en el repositorio.
- **Pruebas sin internet:** se simula el servidor con `MockRestServiceServer`.

## Risks / Trade-offs
- Sin reintentos, un aviso fallido se pierde.
