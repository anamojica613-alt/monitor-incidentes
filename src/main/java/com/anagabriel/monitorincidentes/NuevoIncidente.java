package com.anagabriel.monitorincidentes;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Datos que el cliente puede enviar al crear un incidente. aplicacionId es opcional. */
public record NuevoIncidente(@NotBlank String titulo, @NotNull Long servidorId, Long aplicacionId) {
}
