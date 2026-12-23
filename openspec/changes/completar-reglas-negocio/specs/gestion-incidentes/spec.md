## ADDED Requirements

### Requirement: Sin duplicados abiertos
El sistema MUST rechazar un incidente con el mismo título y servidor que otro sin cerrar,
sin distinguir mayúsculas ni espacios al inicio o final.

#### Scenario: Repetido
- **WHEN** existe un incidente ABIERTO o ASIGNADO igual
- **THEN** responde 409 y no lo crea

#### Scenario: El anterior está cerrado
- **WHEN** el incidente igual está CERRADO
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

## MODIFIED Requirements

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
