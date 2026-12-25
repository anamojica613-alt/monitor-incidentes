-- Único índice: no admite dos clientes con el mismo nombre, sin distinguir mayúsculas.
-- Vive en esta carpeta porque H2 no admite un índice sobre una expresión como lower(nombre).
-- A diferencia de la V2, no lleva "where": un cliente no tiene estado que filtrar.
create unique index cliente_nombre_idx
    on cliente (lower(nombre));
