package com.anagabriel.monitorincidentes;

import java.util.Locale;

public enum Prioridad {
    BAJA, MEDIA, ALTA;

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
