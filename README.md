# Monitor de Incidentes

[![Pruebas](https://github.com/anamojica613-alt/monitor-incidentes/actions/workflows/pruebas.yml/badge.svg)](https://github.com/anamojica613-alt/monitor-incidentes/actions/workflows/pruebas.yml)

Cuando un servidor falla, hay que saber quién lo atiende, cuánto tiempo queda y qué se hizo. Esta aplicación registra incidentes de servidores, les pone prioridad y plazo, controla quién puede hacer qué y guarda la historia de cada cambio.

API REST en Java con Spring Boot y un tablero en Angular. Proyecto de portafolio con datos inventados.

## Capturas
Con datos inventados.

**Lista de incidentes**, con el consumo del plazo:

![Lista de incidentes](docs/img/lista.png)

**Detalle**, con la solución y el historial:

![Detalle de un incidente](docs/img/detalle.png)

**Resumen:**

![Resumen de incidentes](docs/img/resumen.png)

## Demo en vivo

La API y el tablero (Angular) están desplegados en Render: **https://monitor-incidentes.onrender.com**

Para entrar como visitante, con una cuenta de solo lectura (no puede crear, asignar ni cerrar incidentes):
- Usuario: `demo`
- Contraseña: demo1234

(Esta cuenta tiene el rol `CONSULTA`, pensado justo para que cualquiera pueda ver el tablero sin poder cambiar datos.)

Nota: usa el plan gratis de Render, así que si nadie la visita por un rato se "duerme"; el primer ingreso después de eso puede tardar hasta 50 segundos en responder.

## Qué incluye
- **Seguridad:** inicio de sesión con JWT, contraseñas con BCrypt y tres roles (`ADMINISTRADOR`, `TECNICO`, `CONSULTA`).
- **Reglas de negocio:** prioridad automática, plazos según la prioridad, sin incidentes duplicados y solución obligatoria al cerrar.
- **Trazabilidad:** historial de cada cambio, con su autor.
- **Datos:** PostgreSQL con migraciones de Flyway.
- **Tablero:** resumen, lista con barra de plazo, detalle, gestión según el rol y avisos de vencimiento.
- **Avisos:** mensaje a Discord cuando se crea un incidente de prioridad alta.
- **Calidad y entrega:** pruebas con JUnit, Vitest y Postman, Docker y despliegue en Render con base en Neon.

**Tecnologías:** Java 21, Spring Boot 4, Spring Data JPA, PostgreSQL, Flyway, H2 (en las pruebas), BCrypt, Spring Security con JWT, Maven, JUnit, Swagger y OpenSpec.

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

## Tablero web
Pantalla en Angular, en la carpeta `tablero/`, para iniciar sesión, ver el resumen, la lista de incidentes (con una barra de consumo del SLA y alerta de vencimiento) y gestionarlos: ver el detalle completo con su historial, crear incidentes nuevos, asignarlos y cerrarlos dejando registrada la solución. Qué se puede hacer depende del rol: `CONSULTA` solo ve; `TECNICO` y `ADMINISTRADOR` además crean, asignan y cierran. Una campanita de notificaciones en la barra superior avisa de los incidentes vencidos o por vencer. Con la API levantada en el puerto 8080 y Node 24:

```
cd tablero
npm install
npm start
```

Abre http://localhost:4200. Las pruebas se ejecutan con `npm test`.

## Pruebas
- **JUnit:** en IntelliJ, clic derecho en `src/test/java` y "Run All Tests". Hay pruebas unitarias y de integración.
- **Postman:** los casos, clasificados por categoría, están en [docs/pruebas-postman.md](docs/pruebas-postman.md). La colección está en la carpeta `postman`.

## Documentación
- [Rutas, reglas de negocio y errores](docs/api.md)
- [Casos de Postman](docs/pruebas-postman.md)
- [Especificaciones con OpenSpec](openspec/specs/)

## Cómo trabajé y cómo usé IA
Los requisitos se describen con [OpenSpec](openspec/): en casi todas las funciones, primero la propuesta y después el código. La gestión desde el tablero se documentó después de programarla.

Desarrollé el proyecto con ayuda de Claude Code:
- **Escribí yo, con pistas y revisión:** clientes, servidores, historial, usuarios, inicio de sesión, permisos, plazos, informes, aplicaciones y la primera versión del tablero.
- **Hizo la IA:** parte de las primeras reglas (prioridad, capa de servicio, duplicados, fechas, filtro y búsqueda), los avisos a Discord y la gestión desde el tablero.

El detalle, función por función, está en [Cómo usé IA](docs/como-use-ia.md).

## Qué aprendí
- Problema N+1: sin `join fetch`, listar servidores haría una consulta aparte por cada cliente distinto para traer sus datos; con `join fetch` todo llega en una sola consulta, y por eso está así en `ServidorRepository`.
- Un JWT no es secreto: su contenido se puede leer solo con decodificar Base64, sin ninguna clave. Lo que protege al token no es que esté oculto, sino su firma: solo el servidor conoce `JWT_SECRET`, así que nadie puede fabricar un token válido ni alterar uno existente sin que la firma deje de coincidir. Por eso el login responde con el mismo mensaje y el mismo 401 tanto si el usuario no existe como si la contraseña está mal: si fueran distintos, alguien podría usar el login para adivinar, uno por uno, qué nombres de usuario existen.
- La diferencia entre 401 y 403: el 401 es cuando el servidor todavía no sabe quién soy (no mandé token, o el token es inválido o ya expiró); el 403 es cuando el servidor ya sabe perfectamente quién soy, pero mi rol no tiene permiso para esa acción puntual. Por eso CONSULTA recibe 403 al intentar crear un incidente: el token es válido y la autenticación pasó sin problema, solo que ese rol no alcanza para esa ruta.
- Por qué entrar directo a una URL del tablero no es lo mismo que hacerle clic a un link adentro de la app: un clic en un `routerLink` lo resuelve el router de Angular en el propio navegador, sin tocar el servidor. Pero escribir la URL a mano, recargar la página o abrir un link compartido sí es una petición nueva al servidor — y si esa URL tiene la misma forma que una ruta real de la API (`/incidentes/5` serviría tanto para la página de detalle como para `GET /incidentes/{id}`), el servidor no tiene cómo adivinar cuál de las dos querías: gana la que ya tiene un controlador esperando esa ruta. La solución no fue "arreglar" esa ambigüedad, sino quitarla: que las páginas del tablero usen un prefijo que la API nunca usa (`/incidente`, singular, en vez de `/incidentes`, plural).

[Ver todo lo que aprendí](docs/que-aprendi.md).

## Próximos pasos
La versión actual está publicada (ver "Demo en vivo"). No hay pasos comprometidos.
