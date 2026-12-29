# tablero Specification

## Purpose

Ver en el navegador el resumen y la lista de incidentes, y gestionarlos según el rol de la sesión iniciada.

## Requirements

### Requirement: Inicio de sesión
El tablero MUST pedir usuario y contraseña y mostrar los datos solo con una sesión válida.

#### Scenario: Datos correctos
- **WHEN** se envían un usuario y una contraseña correctos
- **THEN** se muestra el resumen

#### Scenario: Datos incorrectos
- **WHEN** la API responde 401
- **THEN** se muestra un mensaje y no se entra

#### Scenario: Sesión vencida o cerrada
- **WHEN** el token vence o se cierra la sesión
- **THEN** se vuelve al inicio de sesión

### Requirement: Resumen
El tablero MUST mostrar el total, los conteos por estado y prioridad y los vencidos.

#### Scenario: Con sesión
- **WHEN** se abre el resumen
- **THEN** los números coinciden con GET /informes/resumen

### Requirement: Lista de incidentes
El tablero MUST mostrar los incidentes por páginas, con filtros por estado, texto y vencidos.

#### Scenario: Filtrar
- **WHEN** se aplica un filtro
- **THEN** se muestran solo los incidentes que lo cumplen

#### Scenario: Sin resultados
- **WHEN** ningún incidente cumple el filtro
- **THEN** se muestra un mensaje en vez de una tabla vacía

### Requirement: Gestión de incidentes
El tablero MUST permitir ver el detalle con su historial a cualquier sesión, y crear, asignar y cerrar solo a ADMINISTRADOR y TECNICO.

#### Scenario: Técnico gestiona
- **WHEN** un TECNICO abre un incidente sin cerrar
- **THEN** puede asignarlo y cerrarlo escribiendo la solución

#### Scenario: Consulta
- **WHEN** un CONSULTA usa el tablero
- **THEN** no ve las acciones de crear, asignar ni cerrar

#### Scenario: Recargar el detalle
- **WHEN** se recarga /incidente/{id}
- **THEN** se vuelve a mostrar la página

### Requirement: Avisos de vencimiento
El tablero MUST mostrar el consumo del plazo de cada incidente y avisar de los vencidos o por vencer.

#### Scenario: Por vencer
- **WHEN** un incidente sin cerrar consumió al menos el 75% de su plazo
- **THEN** aparece en las notificaciones
