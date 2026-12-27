package com.anagabriel.monitorincidentes;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;

// Prueba unitaria: no arranca Spring. Discord se simula con MockRestServiceServer, sin internet.
class AvisoDiscordTest {

    private static final String WEBHOOK = "https://discord.com/api/webhooks/123/abc";

    private MockRestServiceServer servidor;
    private RestClient.Builder constructor;

    private AvisoDiscord avisoCon(String webhookUrl) {
        constructor = RestClient.builder();
        servidor = MockRestServiceServer.bindTo(constructor).build();
        return new AvisoDiscord(constructor, webhookUrl);
    }

    @Test
    void avisaCuandoElIncidenteEsAlta() {
        AvisoDiscord aviso = avisoCon(WEBHOOK);
        servidor.expect(requestTo(WEBHOOK))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json("""
                        {"content": "Incidente ALTA: Portal caido (servidor srv-a, cliente Terpel)",
                         "allowed_mentions": {"parse": []}}
                        """))
                .andRespond(withStatus(HttpStatus.NO_CONTENT));

        aviso.alCrearIncidente(new IncidenteCreado(1L, "Portal caido", Prioridad.ALTA, "srv-a", "Terpel"));

        servidor.verify();
    }

    @Test
    void noAvisaConOtraPrioridad() {
        AvisoDiscord aviso = avisoCon(WEBHOOK);
        // Sin ningún expect(): si llegara una petición, MockRestServiceServer la rechaza en verify().

        aviso.alCrearIncidente(new IncidenteCreado(2L, "Disco lleno", Prioridad.MEDIA, "srv-a", "Terpel"));

        servidor.verify();
    }

    @Test
    void noAvisaSiElWebhookEstaVacio() {
        AvisoDiscord aviso = avisoCon("");

        aviso.alCrearIncidente(new IncidenteCreado(3L, "Portal caido", Prioridad.ALTA, "srv-a", "Terpel"));

        servidor.verify();
    }

    @Test
    void noRevientaSiDiscordNoResponde() {
        AvisoDiscord aviso = avisoCon(WEBHOOK);
        servidor.expect(requestTo(WEBHOOK)).andRespond(withServerError());

        // No debe lanzar ninguna excepción: el fallo solo queda en el log, sin la dirección del webhook.
        aviso.alCrearIncidente(new IncidenteCreado(4L, "Portal caido", Prioridad.ALTA, "srv-a", "Terpel"));

        servidor.verify();
    }
}
