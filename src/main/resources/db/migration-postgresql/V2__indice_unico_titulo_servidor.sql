-- Único índice parcial: solo mira los incidentes que no están cerrados.
-- H2 no admite este "where", por eso vive en su propia carpeta de migraciones,
-- que solo usa la aplicación real, no las pruebas.
create unique index incidente_titulo_servidor_abierto_idx
    on incidente (lower(titulo), lower(servidor))
    where estado <> 'CERRADO';
