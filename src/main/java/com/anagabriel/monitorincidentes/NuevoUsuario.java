package com.anagabriel.monitorincidentes;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Datos que el cliente puede enviar al crear un usuario. */
public record NuevoUsuario(@NotBlank @Size(max = 50) String nombreUsuario,
                           @NotBlank @Size(min = 8, max = 72) String contrasena,
                           @NotNull Rol rol) {
}
