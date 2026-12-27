package com.anagabriel.monitorincidentes;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
public class HistorialIncidente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "incidente_id")
    private Incidente incidente;

    @Enumerated(EnumType.STRING)
    private Accion accion;

    @Column(length = 255)
    private String detalle;

    private Instant fecha;

    @Column(length = 50)
    private String autor;

    public Long getId() { return id; }

    public Incidente getIncidente() { return incidente; }
    public void setIncidente(Incidente incidente) { this.incidente = incidente; }

    public Accion getAccion() { return accion; }
    public void setAccion(Accion accion) { this.accion = accion; }

    public String getDetalle() { return detalle; }
    public void setDetalle(String detalle) { this.detalle = detalle; }

    public Instant getFecha() { return fecha; }
    public void setFecha(Instant fecha) { this.fecha = fecha; }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }
}
