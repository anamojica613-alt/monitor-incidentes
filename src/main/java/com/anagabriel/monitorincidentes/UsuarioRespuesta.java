package com.anagabriel.monitorincidentes;

/** Lo que se devuelve de un usuario: nunca la contraseña ni el hash. */
public record UsuarioRespuesta(Long id, String nombreUsuario, Rol rol) {
}
