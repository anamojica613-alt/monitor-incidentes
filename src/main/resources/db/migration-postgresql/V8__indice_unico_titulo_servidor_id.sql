-- Reemplaza el índice de la V2: compara servidor_id en vez de lower(servidor).
drop index incidente_titulo_servidor_abierto_idx;

create unique index incidente_titulo_servidor_id_abierto_idx
    on incidente (lower(titulo), servidor_id)
    where estado <> 'CERRADO';
