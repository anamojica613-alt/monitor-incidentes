package com.anagabriel.monitorincidentes;

/**
 * Se publica después de guardar un incidente. Lleva los datos ya resueltos (no las entidades)
 * porque {@link AvisoDiscord} lo atiende después de cerrada la transacción, cuando las relaciones
 * perezosas (como el cliente del servidor) ya no se pueden cargar.
 */
public record IncidenteCreado(Long incidenteId, String titulo, Prioridad prioridad,
                               String servidorNombre, String clienteNombre) {
}
