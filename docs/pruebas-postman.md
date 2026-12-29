# Pruebas en Postman

Cada caso tiene un número, una categoría y el resultado esperado. Solo se usan datos inventados.

## Cómo ejecutarlas
1. Inicia la aplicación en IntelliJ (puerto 8080).
2. En Postman: **Import** y elige `postman/monitor-incidentes.postman_collection.json`.
3. En la pestaña **Variables** de la colección, escribe en `adminClave` (valor actual) la contraseña de `admin`, la de `ADMIN_PASSWORD`. No la guardes en el archivo ni la subas. S00 inicia sesión y guarda el token para las demás peticiones.
4. Pulsa **Run**, sin cambiar el orden: S01 a S03 crean el cliente y los servidores de los incidentes, y varios casos usan datos de los anteriores.
5. Anota el resultado en la columna **Postman**.

## Categorías

| Categoría | Qué comprueba | Casos |
|---|---|---|
| Flujo principal | El recorrido normal: crear, asignar y cerrar | P01, P02, P06 |
| Prioridad automática | La prioridad según el título | P08, P09, P10, P11 |
| Duplicados | Que no se repitan incidentes sin cerrar | P03, P04, P05, P07 |
| Seguridad de la entrada | Que el cliente no controle campos del servidor | P12 |
| Filtro y búsqueda | La lista filtrada por estado o por texto | P13, P14, P20, P21, P22 |
| Validaciones y errores | Las respuestas 400, 404 y 409 | P15, P16, P17, P18, P19, P23 |
| Páginas | La lista dividida en páginas y la cabecera X-Total-Count | P24, P25, P26 |
| Clientes | Registrar y listar clientes, sin nombres repetidos | P27, P28, P29, P30, P31, P32, P33 |
| Servidores | Servidores de cada cliente, sin repetir nombre en el mismo | P34, P35, P36, P37, P38, P39, P40 |
| Vínculo | Incidentes sobre servidores registrados | P41, P42, P43, P44 |
| Historial | Registro de cada cambio de un incidente, con su autor | P45, P46, P47, P48, P49, P50, P51, P82 |
| Usuarios | Registrar y listar usuarios sin exponer contraseñas | P52, P53, P54, P55, P56, P57, P58, P59 |
| Autenticación | Inicio de sesión, token y rutas protegidas | P60, P61, P62, P63, P64, P65, P66, P67 |
| Permisos | Qué puede hacer cada rol | P68, P69, P70, P71, P72, P73, P74, P75, P76, P77, P78, P79, P80, P81 |
| Tiempos de atención | Fecha límite, vencidos y autor del historial (P84) | P83, P84, P85, P86, P87 |
| Informes | Resumen de incidentes por estado, prioridad y vencidos | P88, P89 |
| Aplicaciones y responsables | Registrar aplicaciones con dueño, y vincularlas a un incidente | P90, P91, P92, P93, P94, P95, P96, P97, P98, P99, P100, P101, P102, P103, P104, P105 |
| Avisos | Aviso a Discord de un incidente grave (manual) | P106 |
| Tablero | Consultar un incidente y validar la solución al cerrar | P107, P108, P109, P110 |

## Casos

La columna **Verificado** es del 2026-12-23: las mismas peticiones, ejecutadas con un script. Toda la colección (P01 a P59, 62 peticiones contando la preparación) se volvió a ejecutar en Postman el 2026-12-25, con la `V9` y la `V10` aplicadas. Se incluyen los casos de historial (P45 a P51) y los de usuarios (P52 a P59), que crean el primer registro real en la tabla `usuario` de PostgreSQL. El 2026-12-26, ya con el inicio de sesión, se volvió a ejecutar en Postman, incluidos S00 y los casos de autenticación (P60 a P67). Los casos de permisos (P68 a P81) se ejecutaron el 2026-12-26 con toda la colección, en verde. Los casos P83 a P87 se ejecutaron el 2026-12-26 con el `V12` aplicado, en verde. Los casos P88 y P89 (resumen) se ejecutaron el 2026-12-26, en verde: el total coincide con la suma por estado y por prioridad, y Consulta también lo ve. También se confirmó que un incidente anterior a esta migración devuelve un historial vacío (`[]`). El caso de autor (P82) se ejecutó el 2026-12-26: el historial del incidente creado devuelve autor=`admin`. Los casos de aplicaciones y responsables (P90 a P105) se ejecutaron el 2026-12-27, en verde: se crearon un responsable técnico y uno de consulta, una aplicación válida y sus validaciones (servidor inexistente, responsable inexistente, responsable de rol CONSULTA, nombre repetido en el mismo servidor y en otro servidor), el listado por rol (técnico y consulta no registran, consulta sí lista), y la vinculación `aplicacionId` en el incidente (mismo servidor, otro servidor, aplicación inexistente, y sin aplicación).
Desde el 2026-12-29 cerrar exige `solucion`. Ese día se volvió a ejecutar toda la colección con Newman (la herramienta de línea de comandos de Postman), incluidos los casos que cambiaron y P107 a P110, en verde.

| Caso | Categoría | Descripción | Petición | Datos | Esperado | Verificado | Postman |
|---|---|---|---|---|---|---|---|
| P01 | Flujo principal | Crear un incidente | `POST /incidentes` | titulo=`Disco lleno`, servidorId=`srv-a` | 201, estado ABIERTO, prioridad MEDIA, fechaCierre vacío | 201 | Verde |
| P02 | Flujo principal | Asignar responsable | `PUT /incidentes/{id}/asignar?responsable=Laura` | — | 200, estado ASIGNADO, responsable Laura | 200 | Verde |
| P03 | Duplicados | Repetido con el original asignado | `POST /incidentes` | titulo=`Disco lleno`, servidorId=`srv-a` | 409 | 409 | Verde |
| P04 | Duplicados | Repetido con otras mayúsculas y espacios | `POST /incidentes` | titulo=`  DISCO LLENO `, servidorId=`srv-a` | 409 | 409 | Verde |
| P05 | Duplicados | Mismo título en otro servidor | `POST /incidentes` | titulo=`Disco lleno`, servidorId=`srv-b` | 201 | 201 | Verde |
| P06 | Flujo principal | Cerrar (guarda la fecha de cierre) | `PUT /incidentes/{id}/cerrar?solucion=texto` | — | 200, estado CERRADO | 200 | Verde |
| P07 | Duplicados | Repetido cuando el original está cerrado | `POST /incidentes` | titulo=`Disco lleno`, servidorId=`srv-a` | 201 | 201 | Verde |
| P08 | Prioridad automática | Título con 'caido' | `POST /incidentes` | titulo=`Servidor caido`, servidorId=`srv-a` | 201, prioridad ALTA | 201 | Verde |
| P09 | Prioridad automática | Título con 'CAÍDO' en mayúsculas | `POST /incidentes` | titulo=`Correo CAÍDO`, servidorId=`srv-a` | 201, prioridad ALTA | 201 | Verde |
| P10 | Prioridad automática | Título con 'memoria' | `POST /incidentes` | titulo=`Uso de memoria alto`, servidorId=`srv-a` | 201, prioridad MEDIA | 201 | Verde |
| P11 | Prioridad automática | Título sin palabras clave | `POST /incidentes` | titulo=`Certificado por vencer`, servidorId=`srv-a` | 201, prioridad BAJA | 201 | Verde |
| P12 | Seguridad de la entrada | El cliente intenta fijar id, estado y prioridad | `POST /incidentes` | titulo=`Intento de sobrescritura`, servidorId=`srv-a`, id=`1`, estado=`CERRADO`, prioridad=`ALTA`, responsable=`x` | 201, estado ABIERTO, prioridad BAJA, responsable vacío | 201 | Verde |
| P13 | Filtro y búsqueda | Solo los abiertos | `GET /incidentes?estado=ABIERTO` | — | 200, estado ABIERTO | 200 | Verde |
| P14 | Filtro y búsqueda | Estado que no existe | `GET /incidentes?estado=PERDIDO` | — | 400 | 400 | Verde |
| P15 | Validaciones y errores | Título en blanco | `POST /incidentes` | titulo=` `, servidorId=`srv-a` | 400 | 400 | Verde |
| P16 | Validaciones y errores | Sin servidor | `POST /incidentes` | titulo=`Sin servidor` | 400 | 400 | Verde |
| P17 | Validaciones y errores | Cerrar un incidente ya cerrado | `PUT /incidentes/{id}/cerrar?solucion=texto` | — | 409, detail Ya está cerrado | 409 | Verde |
| P18 | Validaciones y errores | Asignar un incidente cerrado | `PUT /incidentes/{id}/asignar?responsable=Laura` | — | 409 | 409 | Verde |
| P19 | Validaciones y errores | Incidente que no existe | `PUT /incidentes/999999/cerrar?solucion=texto` | — | 404, detail No existe | 404 | Verde |
| P20 | Filtro y búsqueda | Buscar por título en mayúsculas | `GET /incidentes?q=CERTIFICADO` | — | 200, titulo Certificado por vencer | 200 | Verde |
| P21 | Filtro y búsqueda | Buscar por servidor y estado | `GET /incidentes?q=srv-b&estado=ABIERTO` | — | 200, titulo Disco lleno | 200 | Verde |
| P22 | Filtro y búsqueda | Texto sin coincidencias ('%' no es comodín) | `GET /incidentes?q=%25` | — | 200, lista vacía | 200 | Verde |
| P23 | Validaciones y errores | Asignar un responsable en blanco | `PUT /incidentes/{id}/asignar?responsable=%20` | — | 400 | 400 | Verde |
| P24 | Páginas | Página de dos incidentes | `GET /incidentes?pagina=0&tamano=2` | — | 200, 2 elementos y X-Total-Count | 200 | Verde |
| P25 | Páginas | Tamaño mayor de 100 | `GET /incidentes?tamano=101` | — | 400 | 400 | Verde |
| P26 | Páginas | Página negativa | `GET /incidentes?pagina=-1` | — | 400 | 400 | Verde |
| P27 | Clientes | Crear un cliente | `POST /clientes` | nombre=`  Comercial Andina  ` | 201, nombre sin espacios | — | Verde |
| P28 | Clientes | Nombre repetido con otras mayúsculas | `POST /clientes` | nombre=`comercial andina` | 409, detail Ya existe un cliente con ese nombre | — | Verde |
| P29 | Clientes | Nombre en blanco | `POST /clientes` | nombre=` ` | 400 | — | Verde |
| P30 | Clientes | Sin nombre | `POST /clientes` | `{}` | 400 | — | Verde |
| P31 | Clientes | Nombre de 101 caracteres | `POST /clientes` | nombre=101 letras | 400 | — | Verde |
| P32 | Clientes | El cliente intenta fijar el id | `POST /clientes` | id del cliente de P27, nombre=`Abarrotes Prueba` | 201, id nuevo | — | Verde |
| P33 | Clientes | Listar clientes por nombre | `GET /clientes` | — | 200, Abarrotes antes que Comercial | — | Verde |
| P34 | Servidores | Crear un servidor | `POST /servidores` | nombre=`  srv-web  `, cliente de P27 | 201, nombre sin espacios y nombre del cliente | — | Verde |
| P35 | Servidores | Repetido en el mismo cliente | `POST /servidores` | nombre=`SRV-WEB`, cliente de P27 | 409 | — | Verde |
| P36 | Servidores | Mismo nombre en otro cliente | `POST /servidores` | nombre=`srv-web`, cliente de P32 | 201 | — | Verde |
| P37 | Servidores | Nombre en blanco | `POST /servidores` | nombre=` ` | 400 | — | Verde |
| P38 | Servidores | Sin cliente | `POST /servidores` | sin clienteId | 400 | — | Verde |
| P39 | Servidores | Cliente que no existe | `POST /servidores` | clienteId=`999999` | 400, detail El cliente no existe | — | Verde |
| P40 | Servidores | Listar servidores con su cliente | `GET /servidores` | — | 200, los dos `srv-web` con su cliente | — | Verde |
| P41 | Vínculo | Incidente en un servidor registrado | `POST /incidentes` | servidorId=el de P34 | 201, servidorId y nombre | — | Verde |
| P42 | Vínculo | Mismo título en servidor homónimo | `POST /incidentes` | servidorId=el de P36 | 201 | — | Verde |
| P43 | Vínculo | Servidor que no existe | `POST /incidentes` | servidorId=`999999` | 400, detail El servidor no existe | — | Verde |
| P44 | Vínculo | Incidentes anteriores al vínculo | `GET /incidentes?tamano=100` | — | 200, los anteriores con servidorId vacío | — | Verde |
| P45 | Historial | Crear un incidente para el historial | `POST /incidentes` | servidorId=`srv-a` | 201 | — | Verde |
| P46 | Historial | Asignar | `PUT /incidentes/{id}/asignar?responsable=Laura` | — | 200 | — | Verde |
| P47 | Historial | Reasignar | `PUT /incidentes/{id}/asignar?responsable=Camila` | — | 200 | — | Verde |
| P48 | Historial | Cerrar | `PUT /incidentes/{id}/cerrar?solucion=texto` | — | 200 | — | Verde |
| P49 | Historial | Cierre repetido | `PUT /incidentes/{id}/cerrar?solucion=texto` | — | 409 | — | Verde |
| P50 | Historial | Consultar el historial | `GET /incidentes/{id}/historial` | — | 200, CREADO, ASIGNADO, ASIGNADO, CERRADO; el cierre trae la solución como detalle | — | Verde |
| P51 | Historial | Historial de un incidente que no existe | `GET /incidentes/999999/historial` | — | 404 | — | Verde |
| P52 | Usuarios | Crear un usuario | `POST /usuarios` | nombreUsuario=`  Laura  `, rol=`TECNICO` | 201, nombre `laura`, sin contraseña ni hash | — | Verde |
| P53 | Usuarios | Usuario repetido con otras mayúsculas | `POST /usuarios` | nombreUsuario=`LAURA` | 409 | — | Verde |
| P54 | Usuarios | Contraseña de 7 caracteres | `POST /usuarios` | contrasena de 7 caracteres | 400 | — | Verde |
| P55 | Usuarios | Contraseña de 74 bytes | `POST /usuarios` | contrasena de 37 letras `ñ` | 400 | — | Verde |
| P56 | Usuarios | Rol que no existe | `POST /usuarios` | rol=`SUPERUSUARIO` | 400 | — | Verde |
| P57 | Usuarios | Usuario sin rol | `POST /usuarios` | sin rol | 400 | — | Verde |
| P58 | Usuarios | Nombre de usuario en blanco | `POST /usuarios` | nombreUsuario en blanco | 400 | — | Verde |
| P59 | Usuarios | Listar usuarios sin contraseñas | `GET /usuarios` | — | 200, ordenados por nombre, sin contraseña ni hash | — | Verde |
| P60 | Autenticación | Iniciar sesión con mayúsculas y espacios | `POST /auth/login` | nombreUsuario=`  ADMIN  ` | 200 con token | — | Verde |
| P61 | Autenticación | Contraseña incorrecta | `POST /auth/login` | contrasena equivocada | 401, mensaje genérico | — | Verde |
| P62 | Autenticación | Usuario que no existe | `POST /auth/login` | nombreUsuario=`nadie` | 401, el mismo mensaje | — | Verde |
| P63 | Autenticación | Iniciar sesión con datos en blanco | `POST /auth/login` | nombre y contraseña en blanco | 400 | — | Verde |
| P64 | Autenticación | Ruta protegida sin token | `GET /incidentes` | sin token | 401 Problem Details | — | Verde |
| P65 | Autenticación | Token inventado | `GET /incidentes` | token falso | 401 | — | Verde |
| P66 | Autenticación | Crear un usuario sin token | `POST /usuarios` | sin token | 401, no lo crea | — | Verde |
| P67 | Autenticación | Documentación sin token | `GET /v3/api-docs` | sin token | 200 | — | Verde |
| P68 | Permisos | Crear un técnico | `POST /usuarios` | rol=`TECNICO` | 201 | — | Verde |
| P69 | Permisos | Crear un usuario de consulta | `POST /usuarios` | rol=`CONSULTA` | 201 | — | Verde |
| P70 | Permisos | Iniciar sesión como técnico | `POST /auth/login` | usuario de P68 | 200 | — | Verde |
| P71 | Permisos | Iniciar sesión como consulta | `POST /auth/login` | usuario de P69 | 200 | — | Verde |
| P72 | Permisos | Consulta ve los incidentes | `GET /incidentes` | — | 200 | — | Verde |
| P73 | Permisos | Consulta no crea incidentes | `POST /incidentes` | — | 403 | — | Verde |
| P74 | Permisos | Técnico crea un incidente | `POST /incidentes` | — | 201 | — | Verde |
| P75 | Permisos | Técnico asigna | `PUT /incidentes/{{idRol}}/asignar?responsable=Laura` | — | 200 | — | Verde |
| P76 | Permisos | Consulta no cierra | `PUT /incidentes/{{idRol}}/cerrar?solucion=texto` | — | 403 | — | Verde |
| P77 | Permisos | Técnico cierra | `PUT /incidentes/{{idRol}}/cerrar?solucion=texto` | — | 200 | — | Verde |
| P78 | Permisos | Consulta ve el historial | `GET /incidentes/{{idRol}}/historial` | — | 200 | — | Verde |
| P79 | Permisos | Técnico no registra clientes | `POST /clientes` | — | 403 | — | Verde |
| P80 | Permisos | Técnico no registra servidores | `POST /servidores` | — | 403 | — | Verde |
| P81 | Permisos | Técnico ve los usuarios, sin contraseñas | `GET /usuarios` | — | 200 | — | Verde |
| P82 | Historial | El historial trae el autor | `GET /incidentes/{{idHist}}/historial` | — | 200, autor=`admin` | — | Verde |
| P83 | Tiempos de atención | Un incidente de prioridad alta vence en 4 horas | `POST /incidentes` | titulo con `caido` | 201, fechaLimite = creación + 4 h, vencido falso | — | Verde |
| P84 | Historial | El historial guarda quién hizo el cambio | `GET /incidentes/{{idPlazo}}/historial` | — | 200, autor `admin` | — | Verde |
| P85 | Tiempos de atención | Cerrado a tiempo no está vencido | `PUT /incidentes/{{idPlazo}}/cerrar?solucion=texto` | — | 200, vencido falso | — | Verde |
| P86 | Tiempos de atención | Filtrar los vencidos | `GET /incidentes?vencidos=true&tamano=100` | — | 200, solo vencidos | — | Verde |
| P87 | Tiempos de atención | Valor inválido en el filtro | `GET /incidentes?vencidos=quizas` | — | 400 | — | Verde |
| P88 | Informes | El resumen cuenta los incidentes | `GET /informes/resumen` | — | 200, total = suma por estado = suma por prioridad | — | Verde |
| P89 | Informes | Consulta ve el resumen | `GET /informes/resumen` | — | 200 | — | Verde |
| P90 | Aplicaciones y responsables | Crear un responsable técnico | `POST /usuarios` | nombreUsuario=`resp-tec` | 201 | 2026-12-27 | Verde |
| P91 | Aplicaciones y responsables | Crear un responsable de rol consulta | `POST /usuarios` | nombreUsuario=`resp-con` | 201 | 2026-12-27 | Verde |
| P92 | Aplicaciones y responsables | Crear una aplicación | `POST /aplicaciones` | nombre=`app-pagos`, servidorId=`srv-a`, responsableId=resp-tec | 201, con servidorNombre y responsableNombre | 2026-12-27 | Verde |
| P93 | Aplicaciones y responsables | Servidor que no existe | `POST /aplicaciones` | servidorId=`999999` | 400, "El servidor no existe" | 2026-12-27 | Verde |
| P94 | Aplicaciones y responsables | Responsable que no existe | `POST /aplicaciones` | responsableId=`999999` | 400, "El responsable no existe" | 2026-12-27 | Verde |
| P95 | Aplicaciones y responsables | Responsable de rol CONSULTA | `POST /aplicaciones` | responsableId=resp-con | 400, "El responsable no puede ser de rol CONSULTA" | 2026-12-27 | Verde |
| P96 | Aplicaciones y responsables | Nombre repetido en el mismo servidor | `POST /aplicaciones` | mismo nombre y servidor que P92, con otras mayúsculas | 409 | 2026-12-27 | Verde |
| P97 | Aplicaciones y responsables | El mismo nombre se repite en otro servidor | `POST /aplicaciones` | mismo nombre que P92, servidorId=`srv-b` | 201 | 2026-12-27 | Verde |
| P98 | Aplicaciones y responsables | Listar las aplicaciones ordenadas por nombre | `GET /aplicaciones` | — | 200, orden alfabético | 2026-12-27 | Verde |
| P99 | Aplicaciones y responsables | Técnico no registra aplicaciones | `POST /aplicaciones` | token técnico | 403 | 2026-12-27 | Verde |
| P100 | Aplicaciones y responsables | Consulta no registra aplicaciones | `POST /aplicaciones` | token consulta | 403 | 2026-12-27 | Verde |
| P101 | Aplicaciones y responsables | Consulta sí ve las aplicaciones | `GET /aplicaciones` | token consulta | 200 | 2026-12-27 | Verde |
| P102 | Aplicaciones y responsables | Incidente con aplicación del mismo servidor | `POST /incidentes` | servidorId=`srv-a`, aplicacionId=app P92 | 201, aplicacionId presente | 2026-12-27 | Verde |
| P103 | Aplicaciones y responsables | Incidente con aplicación de otro servidor | `POST /incidentes` | servidorId=`srv-a`, aplicacionId=app P97 (de `srv-b`) | 400, "La aplicación no es de ese servidor" | 2026-12-27 | Verde |
| P104 | Aplicaciones y responsables | Incidente con aplicación que no existe | `POST /incidentes` | aplicacionId=`999999` | 400, "La aplicación no existe" | 2026-12-27 | Verde |
| P105 | Aplicaciones y responsables | Incidente sin aplicación sigue funcionando | `POST /incidentes` | sin aplicacionId | 201, aplicacionId vacío | 2026-12-27 | Verde |
| P106 | Avisos | Un incidente ALTA avisa en Discord (comprobación manual) | `POST /incidentes` | título que da prioridad ALTA, con `AVISOS_WEBHOOK_URL` configurada | 201 y llega el mensaje al canal | — | Aviso recibido |
| P107 | Tablero | Obtener un incidente | `GET /incidentes/{id}` | — | 200 | — | Verde |
| P108 | Tablero | Incidente que no existe | `GET /incidentes/999999` | — | 404 | — | Verde |
| P109 | Tablero | Cerrar con solución en blanco | `PUT /incidentes/{id}/cerrar?solucion= ` | — | 400 | — | Verde |
| P110 | Tablero | Solución de 256 caracteres | `PUT /incidentes/{id}/cerrar?solucion=aaa…` | — | 400 | — | Verde |

A cada `servidor` y `nombre` de cliente, servidor o usuario la colección le agrega un número distinto en cada ejecución.
