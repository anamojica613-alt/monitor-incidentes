package com.anagabriel.monitorincidentes;

/** Lo que se devuelve de una aplicación, con su servidor y el nombre de su responsable. */
public record AplicacionRespuesta(Long id, String nombre, Long servidorId, String servidorNombre,
                                   Long responsableId, String responsableNombre) {
}
