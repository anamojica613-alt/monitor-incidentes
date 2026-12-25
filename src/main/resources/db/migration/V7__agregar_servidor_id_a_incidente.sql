alter table incidente
    add column servidor_id bigint;

alter table incidente
    add constraint incidente_servidor_id_fkey foreign key (servidor_id) references servidor (id);
