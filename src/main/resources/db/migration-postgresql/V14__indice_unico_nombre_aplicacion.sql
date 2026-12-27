-- Único índice: no admite dos aplicaciones del mismo servidor con el mismo nombre, sin distinguir mayúsculas.
-- Vive en esta carpeta porque H2 no admite un índice sobre una expresión como lower(nombre).
create unique index aplicacion_servidor_nombre_idx
    on aplicacion (servidor_id, lower(nombre));
