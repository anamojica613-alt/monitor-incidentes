package com.anagabriel.monitorincidentes;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Datos que el cliente puede enviar al crear un cliente. */
public record NuevoCliente(@NotBlank @Size(max = 100) String nombre) {
}
