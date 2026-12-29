package com.anagabriel.monitorincidentes;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Datos que el cliente puede enviar al crear un incidente. aplicacionId y observacion
 * son opcionales a nivel de API (el formulario del tablero sí la exige a quien crea
 * el incidente, pero no se obliga aquí para no romper otros clientes existentes).
 */
public record NuevoIncidente(@NotBlank String titulo, @NotNull Long servidorId, Long aplicacionId,
                              String observacion) {
}
