## Why
Es la fase 2 del plan: reglas de negocio y documentación Swagger.
Faltan las reglas de negocio y hay dos fallos comprobados: un POST con `id` sobrescribe un
incidente existente (incluso cerrado) y se puede asignar un responsable vacío.

## What Changes
- Rechazar un incidente repetido sin cerrar (409).
- Guardar fecha de creación y de cierre.
- Filtrar con `GET /incidentes?estado=`, buscar por texto y dividir la lista en páginas.
- Documentar la API con Swagger.
- Ignorar los campos que controla el servidor al crear (corrige la sobrescritura).
- Rechazar un responsable vacío (400).
- Errores con un formato JSON uniforme.
- Mover las reglas a `IncidenteService`.
- Pruebas automáticas con JUnit, escritas junto con cada regla.

## Capabilities

### New Capabilities

### Modified Capabilities
- `gestion-incidentes`: nuevas reglas y validaciones.

## Impact
Controlador, entidad, repositorio, un servicio nuevo, pruebas y README.
Las rutas actuales se mantienen. Se agrega una dependencia: springdoc-openapi (Swagger).
La lista pasa a devolver como máximo 20 incidentes por página si no se pide otro tamaño.
