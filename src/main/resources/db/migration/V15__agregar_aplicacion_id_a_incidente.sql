alter table incidente
    add column aplicacion_id bigint;

alter table incidente
    add constraint incidente_aplicacion_id_fkey foreign key (aplicacion_id) references aplicacion (id);
