package com.anagabriel.monitorincidentes;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Prueba unitaria: no arranca Spring, solo llama al método.
class PrioridadTest {

    @ParameterizedTest
    @CsvSource({
            "Servidor caido, ALTA",
            "Servidor CAÍDO, ALTA",
            "Disco caído, ALTA",
            "Disco lleno, MEDIA",
            "Uso de MEMORIA alto, MEDIA",
            "Certificado por vencer, BAJA"
    })
    void calculaLaPrioridadSegunElTitulo(String titulo, Prioridad esperada) {
        assertEquals(esperada, Prioridad.segunTitulo(titulo));
    }
}
