-- Único índice: no admite dos servidores del mismo cliente con el mismo nombre, sin distinguir mayúsculas.
-- Vive en esta carpeta porque H2 no admite un índice sobre una expresión como lower(nombre).
-- A diferencia de la V4, además del nombre entra el cliente: el mismo nombre sí se repite entre clientes distintos.
create unique index servidor_cliente_nombre_idx
    on servidor (cliente_id, lower(nombre));
