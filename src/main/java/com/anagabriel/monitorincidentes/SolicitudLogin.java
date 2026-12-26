package com.anagabriel.monitorincidentes;

import jakarta.validation.constraints.NotBlank;

/** Datos que el cliente envía para iniciar sesión. */
public record SolicitudLogin(@NotBlank String nombreUsuario, @NotBlank String contrasena) {
}
