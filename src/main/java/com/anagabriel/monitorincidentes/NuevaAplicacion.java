package com.anagabriel.monitorincidentes;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Datos que el cliente puede enviar al crear una aplicación. */
public record NuevaAplicacion(@NotBlank @Size(max = 100) String nombre, @NotNull Long servidorId,
                               @NotNull Long responsableId) {
}
