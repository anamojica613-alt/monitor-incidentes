# gestion-incidentes Specification

## Purpose
Registrar, asignar y cerrar incidentes de servidores mediante una API REST.

## Requirements

### Requirement: Crear incidente
El sistema MUST crear incidentes en estado ABIERTO y sin responsable, y MUST exigir título y el id de un servidor registrado.

#### Scenario: Datos válidos
- **WHEN** se envía POST /incidentes con título y el servidorId de un servidor registrado
- **THEN** responde 201 con el incidente en estado ABIERTO, su servidorId y el nombre del servidor

#### Scenario: Falta un dato
- **WHEN** el título está vacío o falta el servidorId
- **THEN** responde 400

#### Scenario: Servidor que no existe
- **WHEN** el servidorId no corresponde a ningún servidor
- **THEN** responde 400 y no crea el incidente

### Requirement: Prioridad automática
El sistema MUST calcular la prioridad según el título, sin distinguir mayúsculas.

#### Scenario: Servidor caído
- **WHEN** el título contiene "caido" o "caído"
- **THEN** la prioridad es ALTA

#### Scenario: Disco o memoria
- **WHEN** el título contiene "disco" o "memoria" y no indica caída
- **THEN** la prioridad es MEDIA

#### Scenario: Otro título
- **WHEN** el título no contiene esas palabras
- **THEN** la prioridad es BAJA

### Requirement: Listar incidentes
El sistema MUST devolver los incidentes ordenados por id y divididos en páginas, con el total en la cabecera X-Total-Count.

#### Scenario: Listado
- **WHEN** se envía GET /incidentes
- **THEN** responde 200 con los primeros 20 como máximo

#### Scenario: Otra página
- **WHEN** se envía GET /incidentes?pagina=1&tamano=5
- **THEN** devuelve del sexto al décimo

#### Scenario: Valores inválidos
- **WHEN** pagina es negativa o tamano está fuera de 1 a 100
- **THEN** responde 400

### Requirement: Asignar y cerrar
El sistema MUST permitir asignar y cerrar incidentes que no estén cerrados, y MUST exigir al cerrar una solución de hasta 255 caracteres.

#### Scenario: Asignar
- **WHEN** se envía PUT /incidentes/{id}/asignar?responsable=Laura
- **THEN** responde 200 con estado ASIGNADO

#### Scenario: Cerrar
- **WHEN** se envía PUT /incidentes/{id}/cerrar?solucion=texto
- **THEN** responde 200 con estado CERRADO

#### Scenario: Solución inválida
- **WHEN** la solución falta, está en blanco o supera 255 caracteres
- **THEN** responde 400 y el incidente no cambia

#### Scenario: Ya cerrado
- **WHEN** se intenta asignar o cerrar un incidente CERRADO
- **THEN** responde 409

#### Scenario: No existe
- **WHEN** el id no existe
- **THEN** responde 404

### Requirement: Sin duplicados abiertos
El sistema MUST rechazar un incidente con el mismo título y el mismo servidor registrado que otro sin cerrar,
sin distinguir mayúsculas ni espacios al inicio o final del título.

#### Scenario: Repetido
- **WHEN** existe un incidente ABIERTO o ASIGNADO igual
- **THEN** responde 409 y no lo crea

#### Scenario: El anterior está cerrado
- **WHEN** el incidente igual está CERRADO
- **THEN** responde 201

#### Scenario: Servidores con el mismo nombre
- **WHEN** el título coincide pero el servidor es de otro cliente, aunque se llame igual
- **THEN** responde 201

### Requirement: Fechas
El sistema MUST registrar la fecha de creación y la de cierre.

#### Scenario: Al crear
- **WHEN** se crea un incidente
- **THEN** tiene fecha de creación y no tiene fecha de cierre

#### Scenario: Al cerrar
- **WHEN** se cierra
- **THEN** tiene fecha de cierre

### Requirement: Filtro por estado
El sistema MUST permitir filtrar la lista por estado.

#### Scenario: Estado válido
- **WHEN** se envía GET /incidentes?estado=ABIERTO
- **THEN** devuelve solo los abiertos

#### Scenario: Estado inválido
- **WHEN** el estado no existe
- **THEN** responde 400

### Requirement: Campos controlados por el servidor
El sistema MUST ignorar id, estado, responsable, prioridad y fechas enviados al crear.

#### Scenario: POST con un id existente
- **WHEN** el cuerpo incluye el id de otro incidente
- **THEN** crea uno nuevo y el anterior no cambia

### Requirement: Responsable obligatorio
El sistema MUST rechazar un responsable vacío o en blanco.

#### Scenario: Responsable vacío
- **WHEN** se asigna con responsable vacío
- **THEN** responde 400 y el incidente no cambia

### Requirement: Errores uniformes
El sistema MUST responder los errores 400, 404 y 409 en formato Problem Details.

#### Scenario: Error
- **WHEN** una petición falla con 400, 404 o 409
- **THEN** el cuerpo incluye status y detail

### Requirement: Búsqueda por texto
El sistema MUST permitir buscar por un texto contenido en el título o el servidor, sin distinguir mayúsculas.

#### Scenario: Coincidencia
- **WHEN** se envía GET /incidentes?q=disco
- **THEN** devuelve solo los incidentes que contienen "disco" en el título o el servidor

#### Scenario: Búsqueda con estado
- **WHEN** se envían q y estado
- **THEN** devuelve los que cumplen ambos

### Requirement: Documentación de la API
El sistema MUST publicar la documentación de sus rutas con Swagger.

#### Scenario: Consultar la documentación
- **WHEN** se abre /swagger-ui.html en el navegador
- **THEN** se ven las rutas de incidentes

### Requirement: Incidentes anteriores al vínculo
El sistema MUST conservar los incidentes creados antes del vínculo, con el nombre del servidor y sin servidorId.

#### Scenario: Consultar un incidente anterior
- **WHEN** se envía GET /incidentes
- **THEN** el incidente anterior aparece con su nombre de servidor y servidorId vacío

#### Scenario: Cerrar un incidente anterior
- **WHEN** se asigna o se cierra un incidente sin servidorId
- **THEN** funciona igual que antes

### Requirement: Observación al crear
El sistema MUST conservar la observación enviada al crear un incidente, que es opcional.

#### Scenario: Con observación
- **WHEN** se crea un incidente con observacion
- **THEN** la respuesta la incluye

#### Scenario: Sin observación
- **WHEN** se crea un incidente sin observacion
- **THEN** responde 201 con la observación vacía

### Requirement: Consultar un incidente
El sistema MUST devolver un incidente por su id.

#### Scenario: Existe
- **WHEN** se envía GET /incidentes/{id}
- **THEN** responde 200 con el incidente

#### Scenario: No existe
- **WHEN** el id no corresponde a ningún incidente
- **THEN** responde 404
