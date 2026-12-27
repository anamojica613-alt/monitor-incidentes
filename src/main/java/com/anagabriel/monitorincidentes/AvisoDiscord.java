package com.anagabriel.monitorincidentes;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.client.RestClient;

import java.util.List;

/**
 * Avisa en un canal de Discord cuando se crea un incidente de prioridad ALTA, con el webhook de
 * AVISOS_WEBHOOK_URL. Si está vacía, o el incidente no es ALTA, no hace nada.
 * <p>
 * Atiende el evento después del commit ({@code AFTER_COMMIT}: no se avisa de algo que no se
 * guardó) y en un hilo aparte ({@code @Async}: la petición no espera a Discord). Si el envío
 * falla, el incidente ya se guardó y eso no cambia: solo queda un registro en el log, sin la
 * dirección del webhook.
 */
@Component
public class AvisoDiscord {

    private static final Logger log = LoggerFactory.getLogger(AvisoDiscord.class);
    private static final int LIMITE_DISCORD = 2000;

    private final RestClient restClient;
    private final String webhookUrl;

    public AvisoDiscord(RestClient.Builder constructor, @Value("${avisos.webhook-url:}") String webhookUrl) {
        // El tiempo de espera lo pone spring.http.clients.* (application.properties), no este
        // constructor: así el builder que llega en las pruebas (ya atado a MockRestServiceServer)
        // no se pisa con una fábrica de peticiones propia.
        this.restClient = constructor.build();
        this.webhookUrl = webhookUrl;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void alCrearIncidente(IncidenteCreado evento) {
        if (webhookUrl.isBlank() || evento.prioridad() != Prioridad.ALTA) {
            return;
        }
        try {
            restClient.post()
                    .uri(webhookUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new CuerpoAviso(construirTexto(evento), new MencionesPermitidas(List.of())))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RuntimeException e) {
            // Cualquier fallo (Discord no responde, se cae la red, una URL mal formada, etc.) se
            // atrapa aquí a propósito: el aviso es secundario y nunca debe afectar al incidente,
            // que ya se guardó. Nunca se registra la dirección del webhook, solo el tipo de error.
            log.warn("No se pudo enviar el aviso a Discord del incidente {} ({})",
                    evento.incidenteId(), e.getClass().getSimpleName());
        }
    }

    private String construirTexto(IncidenteCreado evento) {
        String texto = "Incidente %s: %s (servidor %s, cliente %s)".formatted(
                evento.prioridad(), evento.titulo(), evento.servidorNombre(), evento.clienteNombre());
        return texto.length() > LIMITE_DISCORD ? texto.substring(0, LIMITE_DISCORD) : texto;
    }

    // allowed_mentions vacío: un título con "@everyone" no debe notificar a todo el canal.
    // Sin "private": Jackson los serializa por reflexión, y así queda igual de visible que el resto.
    record CuerpoAviso(String content, @JsonProperty("allowed_mentions") MencionesPermitidas allowedMentions) {
    }

    record MencionesPermitidas(List<String> parse) {
    }
}
