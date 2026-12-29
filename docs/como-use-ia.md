# Cómo usé IA

[Volver al README](../README.md)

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
- Hizo la IA: la barra de consumo del SLA y su alerta en la lista, el endpoint `GET /incidentes/{id}` y su prueba, la pantalla de detalle con su historial, el formulario de nuevo incidente, el guard por rol, las acciones rápidas de asignar y cerrar en la lista, el desplegable de usuarios para elegir el responsable, los campos de solución (al cerrar) y observación (al crear), la campanita de notificaciones, y el arreglo de una colisión entre la ruta del tablero y la de la API (las páginas pasaron a usar `/incidente`, singular, en vez de `/incidentes`); también corrigió el límite de 255 caracteres de la solución, con su prueba, y las rutas que faltaban en el proxy local. Después, también las fechas en español y el flujo de GitHub Actions.
- Hice yo: decidir cada funcionalidad conversando con la IA, probarlo todo en local (incluyendo resolver yo misma los problemas del entorno: JAVA_HOME, Postgres y JWT_SECRET fuera del IDE), encontrar el error al entrar directo a una URL de incidente, y aprobar cada cambio antes de guardarlo.
