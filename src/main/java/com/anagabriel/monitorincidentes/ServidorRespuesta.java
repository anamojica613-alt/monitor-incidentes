package com.anagabriel.monitorincidentes;

/** Lo que se devuelve de un servidor, con el nombre de su cliente ya resuelto. */
public record ServidorRespuesta(Long id, String nombre, Long clienteId, String clienteNombre) {
}
