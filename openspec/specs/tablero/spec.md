# tablero Specification

## Purpose

Ver en el navegador el resumen y la lista de incidentes, con una sesión iniciada y sin cambiar datos.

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
