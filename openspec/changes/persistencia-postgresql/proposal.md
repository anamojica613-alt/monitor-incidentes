## Why
Hoy los datos están en H2 en memoria y se borran al detener la aplicación. La fase 3 necesita
una base de datos real antes de agregar clientes, servidores e historial.

## What Changes
- La aplicación guarda los datos en PostgreSQL.
- El esquema se crea con migraciones de Flyway.
- La contraseña se lee de una variable de entorno y no se sube al repositorio.
- La base impide dos incidentes iguales sin cerrar, incluso con peticiones simultáneas.
- Las pruebas JUnit siguen con H2, para ejecutarlas sin instalar nada.

## Capabilities

### New Capabilities
- `persistencia`: conservación e integridad de los datos.

### Modified Capabilities

## Impact
`pom.xml`, configuración, migraciones nuevas y README. Las rutas no cambian.
Dependencias nuevas: controlador de PostgreSQL y Flyway.
