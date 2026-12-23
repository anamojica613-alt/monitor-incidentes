package com.anagabriel.monitorincidentes;

import jakarta.validation.constraints.NotBlank;

/** Datos que el cliente puede enviar al crear un incidente. */
public record NuevoIncidente(@NotBlank String titulo, @NotBlank String servidor) {
}
