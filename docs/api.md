# API: rutas, reglas y errores

[Volver al README](../README.md)

## Rutas
| Método y ruta | Qué hace |
|---|---|
| `POST /auth/login` | Recibe `nombreUsuario` y `contrasena` y devuelve un token |
| `GET /incidentes` | Lista los incidentes, de 20 en 20 |
| `GET /incidentes/{id}` | Obtiene un incidente por su id |
| `POST /incidentes` | Crea un incidente con `titulo`, `servidorId` y, si aplica, `aplicacionId` y `observacion` |
| `PUT /incidentes/{id}/asignar?responsable=nombre` | Asigna un responsable |
| `PUT /incidentes/{id}/cerrar?solucion=texto` | Cierra el incidente, dejando registrada la solución |
| `GET /incidentes/{id}/historial` | Muestra los cambios del incidente, del más antiguo al más reciente |
| `GET /clientes` | Lista todos los clientes, ordenados por nombre |
| `POST /clientes` | Registra un cliente con `nombre` |
| `GET /servidores` | Lista los servidores con el nombre de su cliente |
| `POST /servidores` | Registra un servidor con `nombre` y `clienteId` |
| `GET /usuarios` | Lista los usuarios con su rol, ordenados por nombre de usuario |
| `POST /usuarios` | Registra un usuario con `nombreUsuario`, `contrasena` y `rol` |
| `GET /aplicaciones` | Lista las aplicaciones, ordenadas por nombre |
| `POST /aplicaciones` | Registra una aplicación con `nombre`, `servidorId` y `responsableId` |
| `GET /informes/resumen` | Total de incidentes, conteos por estado y por prioridad, y cuántos están vencidos |

La lista de incidentes admite estos parámetros, que se pueden combinar:

| Parámetro | Ejemplo | Para qué sirve |
|---|---|---|
| `estado` | `ABIERTO`, `ASIGNADO` o `CERRADO` | Filtrar por estado |
| `q` | `disco` | Buscar en el título y el servidor |
| `vencidos` | `true` | Solo los incidentes fuera de plazo |
| `pagina` y `tamano` | `pagina=0&tamano=20` | Dividir en páginas (tamaño máximo 100) |

La cabecera `X-Total-Count` indica el total de resultados.

## Reglas de negocio
- **Prioridad automática** según el título: "caido" o "caído" es ALTA; "disco" o "memoria", MEDIA; el resto, BAJA.
- **Sin duplicados:** no se puede repetir título y servidor registrado mientras el anterior no esté cerrado. En el título no importan las mayúsculas ni los espacios al inicio o final. Además de la validación en el código, un índice único parcial en PostgreSQL lo impide aunque lleguen dos peticiones a la vez.
- **Fechas:** se guardan la de creación y la de cierre, en UTC.
- Un incidente cerrado no se puede asignar ni volver a cerrar.
- El servidor controla el id, el estado, la prioridad y las fechas.
- **Clientes:** el nombre es obligatorio, de 100 caracteres como máximo, y se guarda sin espacios al inicio ni al final. No se repite aunque cambien las mayúsculas; un índice único en PostgreSQL lo garantiza.
- **Servidores:** pertenecen a un cliente que debe existir. El nombre sigue las mismas reglas y no se repite dentro del mismo cliente; dos clientes sí pueden usar el mismo.
- **Incidentes y servidores:** un incidente nuevo necesita un servidor registrado. Los anteriores a esta regla se conservan con el nombre del servidor y sin `servidorId`.
- **Historial:** se guarda un registro cada vez que un incidente se crea, se asigna o se cierra, en la misma transacción que el cambio, junto con el nombre de quien lo hizo. Los incidentes anteriores a esta regla empiezan sin registros, y los registros anteriores al autor quedan sin autor.
- **Tiempos de atención:** cada incidente nuevo tiene una `fechaLimite` según su prioridad: ALTA 4 horas, MEDIA 24 y BAJA 72. Está `vencido` si sigue abierto pasado el plazo o se cerró después. Los incidentes anteriores no tienen plazo.
- **Observación:** quien crea el incidente puede describir qué está pasando. Es opcional a nivel de API (para no romper nada que ya cree incidentes sin ella), pero el tablero la exige siempre.
- **Solución al cerrar:** cerrar un incidente exige escribir cómo se resolvió, igual que el responsable al asignar; no puede ir en blanco. Queda guardada como el detalle de ese cambio en el historial.
- **Usuarios:** el nombre de usuario tiene 50 caracteres como máximo, se guarda en minúsculas y sin espacios al inicio ni al final, y no se repite. El rol es `ADMINISTRADOR`, `TECNICO` o `CONSULTA`.
- **Contraseñas:** de 8 caracteres como mínimo y 72 bytes como máximo. Solo se guarda su hash BCrypt y ninguna respuesta las incluye.

- **Inicio de sesión:** `POST /auth/login` devuelve un token JWT que vence en 1 hora. Las demás rutas, salvo la documentación, lo exigen en la cabecera `Authorization: Bearer <token>`.
- **Primer administrador:** si no hay ninguno, al arrancar se crea `admin` con la contraseña de `ADMIN_PASSWORD`.

- **Permisos por rol:** todos ven incidentes, historial, clientes, servidores y el resumen; `ADMINISTRADOR` y `TECNICO` crean, asignan y cierran incidentes; solo `ADMINISTRADOR` registra clientes y servidores y usa `/usuarios`.

- **Autor del cambio:** cada registro nuevo del historial guarda el nombre de quien hizo el cambio, tomado de la sesión.

- **Informes:** el resumen cuenta todos los estados y todas las prioridades, aunque algún conteo sea cero, y los calcula la base de datos en vez de traer los incidentes a memoria. Los `vencidos` del resumen usan la misma regla que el filtro de la lista.

- **Aplicaciones y responsables:** una aplicación pertenece a un servidor que debe existir, y tiene un responsable (`TECNICO` o `ADMINISTRADOR`, nunca `CONSULTA`) que también debe existir. Su nombre no se repite dentro del mismo servidor, sin importar las mayúsculas, pero sí puede repetirse en servidores distintos. Solo `ADMINISTRADOR` registra aplicaciones; todos los roles las listan. Un incidente puede indicar opcionalmente una `aplicacionId`, que debe pertenecer al mismo servidor del incidente.
- **Avisos a Discord:** al crear un incidente de prioridad ALTA, se envía un aviso al canal de Discord configurado en `AVISOS_WEBHOOK_URL` (título, prioridad, servidor y cliente). Si la variable está vacía, o la prioridad no es ALTA, no se envía nada. Si Discord no responde, el incidente se crea igual: el fallo solo queda en el log, sin la dirección del webhook.

## Errores
Usan el formato Problem Details, con `status` y `detail`.

| Código | Cuándo |
|---|---|
| 400 | Datos o parámetros inválidos, responsable en blanco o cliente, servidor, responsable o aplicación inexistente al registrar |
| 401 | Falta el token, no es válido o venció; o el usuario o la contraseña no son correctos |
| 403 | El rol no permite la acción |
| 404 | El incidente no existe |
| 409 | El incidente, el cliente, el servidor, el usuario o la aplicación está repetido, o el incidente ya está cerrado |
