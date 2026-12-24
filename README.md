# Monitor de Incidentes

API REST para registrar, asignar y cerrar incidentes de servidores.
Proyecto de portafolio con datos inventados.

**Tecnologías:** Java 21, Spring Boot 4, Spring Data JPA, H2 (en memoria), Maven, JUnit, Swagger y OpenSpec.

## Cómo ejecutarlo
1. Abre el proyecto en IntelliJ IDEA.
2. Ejecuta `MonitorincidentesApplication`.
3. Abre la documentación interactiva: http://localhost:8080/swagger-ui.html

La base de datos está en memoria: los datos se borran al detener la aplicación.

## Rutas
| Método y ruta | Qué hace |
|---|---|
| `GET /incidentes` | Lista los incidentes, de 20 en 20 |
| `POST /incidentes` | Crea un incidente con `titulo` y `servidor` |
| `PUT /incidentes/{id}/asignar?responsable=nombre` | Asigna un responsable |
| `PUT /incidentes/{id}/cerrar` | Cierra el incidente |

La lista admite estos parámetros, que se pueden combinar:

| Parámetro | Ejemplo | Para qué sirve |
|---|---|---|
| `estado` | `ABIERTO`, `ASIGNADO` o `CERRADO` | Filtrar por estado |
| `q` | `disco` | Buscar en el título y el servidor |
| `pagina` y `tamano` | `pagina=0&tamano=20` | Dividir en páginas (tamaño máximo 100) |

La cabecera `X-Total-Count` indica el total de resultados.

## Reglas de negocio
- **Prioridad automática** según el título: "caido" o "caído" es ALTA; "disco" o "memoria", MEDIA; el resto, BAJA.
- **Sin duplicados:** no se puede repetir título y servidor mientras el anterior no esté cerrado. No importan las mayúsculas ni los espacios al inicio o final.
- **Fechas:** se guardan la de creación y la de cierre, en UTC.
- Un incidente cerrado no se puede asignar ni volver a cerrar.
- El servidor controla el id, el estado, la prioridad y las fechas.

## Errores
Usan el formato Problem Details, con `status` y `detail`.

| Código | Cuándo |
|---|---|
| 400 | Datos o parámetros inválidos, o responsable en blanco |
| 404 | El incidente no existe |
| 409 | El incidente está repetido o ya está cerrado |

## Pruebas
- **JUnit:** en IntelliJ, clic derecho en `src/test/java` y "Run All Tests". Hay pruebas unitarias y de integración.
- **Postman:** los casos, clasificados por categoría, están en [docs/pruebas-postman.md](docs/pruebas-postman.md). La colección está en la carpeta `postman`.

## Cómo trabajé
Los requisitos y las reglas se describen con [OpenSpec](openspec/): primero la propuesta y después el código.

## Cómo usé IA
Desarrollé este proyecto con ayuda de Claude Code.
- **Hizo la IA:** la prioridad, la capa de servicio, el DTO, los duplicados, las fechas, el filtro, la búsqueda, sus pruebas y la documentación de OpenSpec y Postman.
- **Hice yo, con su guía:** la validación del responsable, el formato de errores, las páginas y Swagger, con sus pruebas.
- **También me encargué de:** definir los requisitos, aprobar cada cambio y ejecutar las pruebas en Postman.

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

## Próximos pasos
1. PostgreSQL, clientes, servidores e historial.
2. Usuarios, roles y seguridad (JWT).
3. Tiempos de atención, avisos a Teams e informes.
4. Tablero en Angular.
5. Docker y publicación.
