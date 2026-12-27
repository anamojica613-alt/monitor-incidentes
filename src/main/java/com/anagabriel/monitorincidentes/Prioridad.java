package com.anagabriel.monitorincidentes;

import java.time.Duration;
import java.util.Locale;

public enum Prioridad {
    BAJA(Duration.ofHours(72)),
    MEDIA(Duration.ofHours(24)),
    ALTA(Duration.ofHours(4));

    private final Duration plazo;

    Prioridad(Duration plazo) {
        this.plazo = plazo;
    }

    public Duration getPlazo() {
        return plazo;
    }

    public static Prioridad segunTitulo(String titulo) {
        String texto = titulo.toLowerCase(Locale.ROOT);
        if (texto.contains("caido") || texto.contains("caído")) {
            return ALTA;
        }
        if (texto.contains("disco") || texto.contains("memoria")) {
            return MEDIA;
        }
        return BAJA;
    }
}
