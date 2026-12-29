# Monitor de Incidentes

API REST para registrar, asignar y cerrar incidentes de servidores.
Proyecto de portafolio con datos inventados.

**Tecnologías:** Java 21, Spring Boot 4, Spring Data JPA, PostgreSQL, Flyway, H2 (en las pruebas), BCrypt, Spring Security con JWT, Maven, JUnit, Swagger y OpenSpec.

## Demo en vivo

La API y el tablero (Angular) están desplegados en Render: **https://monitor-incidentes.onrender.com**

Para entrar como visitante, con una cuenta de solo lectura (no puede crear, asignar ni cerrar incidentes):
- Usuario: `demo`
- Contraseña: demo1234

(Esta cuenta tiene el rol `CONSULTA`, pensado justo para que cualquiera pueda ver el tablero sin poder cambiar datos.)

Nota: usa el plan gratis de Render, así que si nadie la visita por un rato se "duerme"; el primer ingreso después de eso puede tardar hasta 50 segundos en responder.

## Versión 1.0
Registrar, asignar y cerrar incidentes, con prioridad automática, control de duplicados, filtro, búsqueda, páginas, PostgreSQL con Flyway, Swagger, pruebas y Docker. Lo que queda para después está en "Próximos pasos".

## Ejecutar con Docker
1. Instala Docker Desktop.
2. Crea un archivo `.env` en la raíz con `DB_PASSWORD=`, `JWT_SECRET=` (una clave al azar de 32 bytes o más), `ADMIN_PASSWORD=` (de 8 caracteres como mínimo) y, si quieres avisos de incidentes graves en Discord, `AVISOS_WEBHOOK_URL=` (si se deja vacía, no se envía nada).
3. Ejecuta `docker compose up --build`.
4. Abre http://localhost:8080/swagger-ui.html

Para detenerlo: `docker compose down`. Los datos se conservan.

## Cómo ejecutarlo
1. Instala PostgreSQL y crea la base `monitor`.
2. En IntelliJ, define las variables de entorno `DB_USER`, `DB_PASSWORD`, `JWT_SECRET` y `ADMIN_PASSWORD` en la configuración de ejecución (Run/Debug Configurations).
3. Ejecuta `MonitorincidentesApplication`. Flyway crea las tablas automáticamente.
4. Abre la documentación interactiva: http://localhost:8080/swagger-ui.html

Los datos se guardan en PostgreSQL y sobreviven a un reinicio. Las pruebas JUnit siguen usando H2 en memoria.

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

## Tablero web
Pantalla en Angular, en la carpeta `tablero/`, para iniciar sesión, ver el resumen, la lista de incidentes (con una barra de consumo del SLA y alerta de vencimiento) y gestionarlos: ver el detalle completo con su historial, crear incidentes nuevos, asignarlos y cerrarlos dejando registrada la solución. Qué se puede hacer depende del rol: `CONSULTA` solo ve; `TECNICO` y `ADMINISTRADOR` además crean, asignan y cierran. Una campanita de notificaciones en la barra superior avisa de los incidentes vencidos o por vencer. Con la API levantada en el puerto 8080 y Node 24:

```
cd tablero
npm install
npm start
```

Abre http://localhost:4200. Las pruebas se ejecutan con `npm test`.

## Errores
Usan el formato Problem Details, con `status` y `detail`.

| Código | Cuándo |
|---|---|
| 400 | Datos o parámetros inválidos, responsable en blanco o cliente, servidor, responsable o aplicación inexistente al registrar |
| 401 | Falta el token, no es válido o venció; o el usuario o la contraseña no son correctos |
| 403 | El rol no permite la acción |
| 404 | El incidente no existe |
| 409 | El incidente, el cliente, el servidor, el usuario o la aplicación está repetido, o el incidente ya está cerrado |

## Pruebas
- **JUnit:** en IntelliJ, clic derecho en `src/test/java` y "Run All Tests". Hay pruebas unitarias y de integración.
- **Postman:** los casos, clasificados por categoría, están en [docs/pruebas-postman.md](docs/pruebas-postman.md). La colección está en la carpeta `postman`.

## Cómo trabajé
Los requisitos y las reglas se describen con [OpenSpec](openspec/): primero la propuesta y después el código.

## Cómo usé IA
Desarrollé este proyecto con ayuda de Claude Code. Limité a propósito cuánto le pedía, para aprender más.

**Reglas de negocio (fase 2)**
- **Hizo la IA:** la prioridad, la capa de servicio, el DTO, los duplicados, las fechas, el filtro, la búsqueda, sus pruebas y la documentación de OpenSpec y Postman.
- **Hice yo, con su guía:** la validación del responsable, el formato de errores, las páginas y Swagger, con sus pruebas.
- **También me encargué de:** definir los requisitos, aprobar cada cambio y ejecutar las pruebas en Postman.

**Persistencia con PostgreSQL (fase 3)**
- La IA se limitó a revisar y planear.
- Hice yo: instalar PostgreSQL, crear la base `monitor`, las variables de entorno `DB_USER`/`DB_PASSWORD`, la migración de Flyway, el índice único parcial y la verificación de persistencia.

**Docker (versión 1.0)**
- Hice yo, con huecos y pistas de la IA: el Dockerfile, `.dockerignore` y `compose.yaml`.
- Hizo la IA: la propuesta de OpenSpec, la instalación de WSL y Docker Desktop y la comprobación final.

**Clientes**
- Hice yo, con pistas y revisión de la IA: las migraciones, la entidad, el repositorio, el servicio, el controlador, el DTO y sus pruebas JUnit; también ejecuté las pruebas en Postman.
- Hizo la IA: la propuesta de OpenSpec, los casos de Postman y esta documentación.

**Servidores**
- Hice yo, con pistas y revisión de la IA: las migraciones, la relación con cliente, los DTO, el repositorio, el servicio, el controlador y sus pruebas JUnit; también ejecuté las pruebas en Postman.
- Hizo la IA: la propuesta de OpenSpec, los casos de Postman y esta documentación.

**Vínculo de incidentes con servidores**
- Hice yo, con pistas y revisión de la IA: las migraciones, la relación en la entidad, los cambios del DTO, repositorio y servicio, y las pruebas JUnit; también ejecuté las pruebas en Postman.
- Hizo la IA: la propuesta de OpenSpec, la colección de Postman y esta documentación.

**Historial**
- Hice yo, con pistas y revisión de la IA: la migración, el enum, la entidad, el repositorio, el DTO, los cambios del servicio y el controlador, y las pruebas JUnit; también ejecuté a mano las peticiones en Postman.
- Hizo la IA: la propuesta de OpenSpec, los casos de Postman y esta documentación.

**Usuarios**
- Hice yo, con pistas y revisión de la IA: la dependencia, la migración, el enum, la entidad, el repositorio, los DTO, la configuración del codificador, el servicio, el controlador y sus pruebas JUnit; también ejecuté las pruebas en Postman.
- Hizo la IA: la propuesta de OpenSpec, los casos de Postman, la revisión del archivo de pruebas y esta documentación.

**Inicio de sesión**
- Hice yo, con pistas y revisión de la IA: las dependencias y variables, el primer administrador, la firma del token, el login, las rutas protegidas y sus pruebas JUnit; también ejecuté las pruebas en Postman.
- Hizo la IA: la propuesta de OpenSpec, la colección y los casos de Postman y esta documentación.

**Permisos por rol**
- Hice yo, con pistas y revisión de la IA: las reglas por ruta, el convertidor del rol, la respuesta 403 y las pruebas JUnit; también ejecuté las pruebas en Postman.
- Hizo la IA: la propuesta de OpenSpec, los casos de Postman y esta documentación.

**Autor en el historial**
- Hice yo, con pistas y revisión de la IA: la migración, la entidad, el DTO, los cambios del servicio y el controlador, y la prueba JUnit; también ejecuté las pruebas en Postman.
- Hizo la IA: la propuesta de OpenSpec, el caso de Postman y esta documentación.

**Tiempos de atención**
- Hice yo, con pistas y revisión de la IA: el plazo en `Prioridad`, la migración, el campo en la entidad, la fecha límite al crear, el campo `vencido`, el filtro y las pruebas JUnit; también ejecuté las pruebas en Postman.
- Hizo la IA: la propuesta de OpenSpec, los casos de Postman y esta documentación.

**Informes**
- Hice yo, con pistas y revisión de la IA: las consultas de conteo, el DTO, el servicio, el controlador, la regla de acceso y la prueba JUnit; también ejecuté las pruebas en Postman.
- Hizo la IA: la propuesta de OpenSpec, los casos de Postman y esta documentación.

**Aplicaciones y responsables**
- Hice yo, con pistas y revisión de la IA: las migraciones, la entidad y el repositorio, los DTO, el servicio, el controlador, la regla de acceso y las pruebas JUnit; también ejecuté las pruebas en Postman.
- Hizo la IA: la propuesta de OpenSpec, los casos de Postman y esta documentación.

**Avisos a Discord**
- Hizo la IA: la propuesta de OpenSpec, el componente que envía el aviso, el evento que lo dispara, sus pruebas JUnit y esta documentación.
- También me encargué de: aprobar el diseño, crear el webhook en Discord y confirmar que el aviso llega.

**Tablero en Angular**
- Hice yo, con pistas y revisión de la IA: el proyecto Angular, el proxy, las rutas, el servicio de sesión, el interceptor, el guard, las pantallas y las pruebas; también lo comprobé en el navegador.
- Hizo la IA: la propuesta de OpenSpec y esta documentación.

**Tablero: detalle, creación, SLA, solución, observación y notificaciones**
- Hizo la IA: la barra de consumo del SLA y su alerta en la lista, el endpoint `GET /incidentes/{id}` y su prueba, la pantalla de detalle con su historial, el formulario de nuevo incidente, el guard por rol, las acciones rápidas de asignar y cerrar en la lista, el desplegable de usuarios para elegir el responsable, los campos de solución (al cerrar) y observación (al crear), la campanita de notificaciones, y el arreglo de una colisión entre la ruta del tablero y la de la API (las páginas pasaron a usar `/incidente`, singular, en vez de `/incidentes`); también corrigió el límite de 255 caracteres de la solución, con su prueba, y las rutas que faltaban en el proxy local.
- Hice yo: decidir cada funcionalidad conversando con la IA, probarlo todo en local (incluyendo resolver yo misma los problemas del entorno: JAVA_HOME, Postgres y JWT_SECRET fuera del IDE), encontrar el error al entrar directo a una URL de incidente, y aprobar cada cambio antes de guardarlo.

## Qué aprendí
- El puerto 8080 queda ocupado si ejecuto la aplicación dos veces.
- El Maven del proyecto no era compatible con mi IntelliJ; usé el incluido (Bundled).
- En Java no se puede poner guion en el nombre de un paquete.
- Un enum de Java puede tener métodos; así la regla de prioridad vive junto a sus valores.
- Recibir la entidad en un POST permitía enviar un `id` y sobrescribir otro incidente; un DTO (`record`) limita lo que el cliente puede enviar.
- Spring Data crea consultas a partir del nombre del método; las más complejas se escriben con `@Query`.
- `Page` y `Pageable` dividen los resultados sin cargar toda la lista.
- `Instant` representa un momento exacto en UTC, sin depender de la zona horaria del equipo.
- MockMvc prueba las rutas sin abrir un puerto.
- Una dependencia que Spring Boot no administra necesita su versión en `pom.xml`.
- Flyway versiona el esquema con migraciones numeradas; Hibernate deja de crear tablas y solo valida (`ddl-auto=validate`).
- Las credenciales van en variables de entorno, no en `application.properties`, porque ese archivo sí se sube al repositorio.
- H2 no admite un índice único parcial con `WHERE`; por eso esa migración vive en una carpeta aparte que solo usa PostgreSQL.
- `saveAndFlush` obliga a enviar el INSERT dentro del propio método, así el error de duplicado se puede atrapar ahí mismo.
- Dónde vive una migración no se decide por si lleva `where` o no, sino por lo que soporta el motor de base de datos: la `V4` está en `migration-postgresql` porque H2 no admite un índice sobre una expresión como `lower(nombre)`; la ausencia de `where` solo explica en qué se diferencia de la `V2`.
- Problema N+1: sin `join fetch`, listar servidores haría una consulta aparte por cada cliente distinto para traer sus datos; con `join fetch` todo llega en una sola consulta, y por eso está así en `ServidorRepository`.
- Cuando el DTO de entrada deja de aceptar un string y pasa a pedir el id de otra entidad, el "duplicado" ya no se compara por texto sino por ese id navegando la relación (`servidorRegistrado.id` en el nombre del método); ahí conviene mover también la unicidad, en vez de dejarla atada al nombre.
- El historial no es una tabla más: es una bitácora que depende de que la escritura real haya ocurrido primero (por eso `CREADO` va después del `try`). Verificarlo con una migración nueva son dos pruebas distintas: que lo nuevo se registre bien y que lo anterior no se rompa (de ahí el `[]` del incidente antiguo).
- Un hash como BCrypt no se puede "destraducir" a la contraseña original, ni siquiera con acceso directo a la base de datos. Quien robe la tabla `usuario` no se lleva contraseñas reales: solo puede intentar adivinarlas una por una, y BCrypt es lento a propósito para frenar esos intentos.
- Un JWT no es secreto: su contenido se puede leer solo con decodificar Base64, sin ninguna clave. Lo que protege al token no es que esté oculto, sino su firma: solo el servidor conoce `JWT_SECRET`, así que nadie puede fabricar un token válido ni alterar uno existente sin que la firma deje de coincidir. Por eso el login responde con el mismo mensaje y el mismo 401 tanto si el usuario no existe como si la contraseña está mal: si fueran distintos, alguien podría usar el login para adivinar, uno por uno, qué nombres de usuario existen.
- La diferencia entre 401 y 403: el 401 es cuando el servidor todavía no sabe quién soy (no mandé token, o el token es inválido o ya expiró); el 403 es cuando el servidor ya sabe perfectamente quién soy, pero mi rol no tiene permiso para esa acción puntual. Por eso CONSULTA recibe 403 al intentar crear un incidente: el token es válido y la autenticación pasó sin problema, solo que ese rol no alcanza para esa ruta.

- Por qué `fechaLimite` se guarda y `vencido` no: `fechaLimite` queda fija desde que se crea el incidente, y hace falta guardarla para poder compararla en la consulta del filtro (`GET /incidentes?vencidos=true`), que la base de datos resuelve en SQL. `vencido`, en cambio, no es un hecho del pasado sino del instante en que se pregunta: un incidente abierto puede estar sin vencer ahora y vencido una hora después, sin que nadie lo haya tocado. Guardarlo obligaría a actualizarlo con un proceso aparte (y quedaría desactualizado entre una corrida y otra); calcularlo cada vez, comparando contra `Instant.now()` (o contra `fechaCierre` si ya se cerró), garantiza que siempre está al día.

- Por qué el resumen no usa un `group by`: un `group by prioridad` solo devuelve una fila por cada valor que ya existe en la tabla, así que una prioridad sin ningún incidente (por ejemplo BAJA, si todavía no hay ninguno) desaparecería en vez de salir en cero. Contar cada valor del enum por separado (`countByEstado`, `countByPrioridad`) sí garantiza que los tres estados y las tres prioridades aparezcan siempre, aunque su conteo sea cero.

- El índice único de aplicación es sobre dos columnas (`servidor_id, lower(nombre)`), no sobre una sola: así el mismo nombre no se repite dentro de un servidor, pero sí puede repetirse en otro, porque la base compara la pareja completa, no cada columna por separado.
- La llave foránea de `responsable_id` hacia `usuario` solo le garantiza a la base que ese id exista; no sabe nada de roles. Que el responsable no pueda ser `CONSULTA` es una regla de negocio y por eso vive en el servicio, no en la migración: la base de datos protege la integridad referencial, pero las reglas de dominio las valida el código.
- Por qué `saveAndFlush` también hizo falta aquí: sin forzar el INSERT dentro del `try`, el error de nombre repetido (que solo el índice único detecta, no la comprobación `existsBy...` si dos peticiones llegan casi al mismo tiempo) aparecería después, cuando Spring ya cerró el método, y el `catch` nunca lo alcanzaría.
- `@TransactionalEventListener(phase = AFTER_COMMIT)` atiende el evento cuando la transacción ya cerró, y con ella la sesión de Hibernate: si el evento llevara la entidad `Servidor`, leer su `cliente` (una relación perezosa) lanzaría `LazyInitializationException`. Por eso `IncidenteCreado` solo lleva valores ya resueltos (`String`, `Long`, `Prioridad`), nunca una entidad.
- Un error que no se vio al escribir el código sino al correr la prueba: `MockRestServiceServer.bindTo(builder)` instala su propia fábrica de peticiones en ese builder; si el componente luego llama `.requestFactory(...)` en el mismo builder para poner un timeout, se la pisa, y la prueba termina llamando a Discord de verdad. La solución fue mover los timeouts a `spring.http.clients.*` en `application.properties`, para no tocar el builder en el componente.

- Un guard de Angular (`authGuard`) no es seguridad real: solo evita que se muestre una pantalla si no hay token guardado, pero cualquiera podría saltárselo desde las herramientas del navegador. La seguridad de verdad sigue viviendo en la API (el filtro de Spring Security que rechaza sin token o con el rol equivocado); el guard solo evita una llamada que de todas formas la API va a rechazar, y le ahorra al usuario ver una pantalla rota pidiendo datos que nunca van a llegar, mandándolo directo al login.
- Un guard de Angular (`authGuard`) no es seguridad real: solo evita que se muestre una pantalla si no hay token guardado, y se puede saltar desde las herramientas del navegador. La seguridad está en la API, donde Spring Security rechaza las peticiones sin token o con un rol sin permiso. El guard le ahorra al usuario ver una pantalla sin datos y lo manda directo al inicio de sesión.

- Por qué entrar directo a una URL del tablero no es lo mismo que hacerle clic a un link adentro de la app: un clic en un `routerLink` lo resuelve el router de Angular en el propio navegador, sin tocar el servidor. Pero escribir la URL a mano, recargar la página o abrir un link compartido sí es una petición nueva al servidor — y si esa URL tiene la misma forma que una ruta real de la API (`/incidentes/5` serviría tanto para la página de detalle como para `GET /incidentes/{id}`), el servidor no tiene cómo adivinar cuál de las dos querías: gana la que ya tiene un controlador esperando esa ruta. La solución no fue "arreglar" esa ambigüedad, sino quitarla: que las páginas del tablero usen un prefijo que la API nunca usa (`/incidente`, singular, en vez de `/incidentes`, plural).

## Próximos pasos
1. Publicación en un servidor.
