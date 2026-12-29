package com.anagabriel.monitorincidentes;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.time.Instant;

@Entity
public class Incidente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String titulo;

    @Column(columnDefinition = "text")
    private String observacion;

    @NotBlank
    private String servidor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "servidor_id")
    private Servidor servidorRegistrado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aplicacion_id")
    private Aplicacion aplicacion;

    private String responsable;

    @Enumerated(EnumType.STRING)
    private Estado estado = Estado.ABIERTO;

    @Enumerated(EnumType.STRING)
    private Prioridad prioridad;

    private Instant fechaCreacion;

    private Instant fechaCierre;

    private Instant fechaLimite;

    public Long getId() { return id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }

    public String getServidor() { return servidor; }
    public void setServidor(String servidor) { this.servidor = servidor; }

    @JsonIgnore
    public Servidor getServidorRegistrado() { return servidorRegistrado; }
    public void setServidorRegistrado(Servidor servidorRegistrado) { this.servidorRegistrado = servidorRegistrado; }

    public Long getServidorId() {
        return servidorRegistrado == null ? null : servidorRegistrado.getId();
    }

    @JsonIgnore
    public Aplicacion getAplicacion() { return aplicacion; }
    public void setAplicacion(Aplicacion aplicacion) { this.aplicacion = aplicacion; }

    public Long getAplicacionId() {
        return aplicacion == null ? null : aplicacion.getId();
    }

    public String getResponsable() { return responsable; }
    public void setResponsable(String responsable) { this.responsable = responsable; }

    public Prioridad getPrioridad() { return prioridad; }
    public void setPrioridad(Prioridad prioridad) { this.prioridad = prioridad; }

    public Instant getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(Instant fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public Instant getFechaCierre() { return fechaCierre; }
    public void setFechaCierre(Instant fechaCierre) { this.fechaCierre = fechaCierre; }

    public Instant getFechaLimite() { return fechaLimite; }
    public void setFechaLimite(Instant fechaLimite) { this.fechaLimite = fechaLimite; }

    // No se guarda: cambia solo con el paso del tiempo. Sale en el JSON como "vencido".
    public boolean isVencido() {
        if (fechaLimite == null) {
            return false;
        }
        Instant referencia = estado == Estado.CERRADO ? fechaCierre : Instant.now();
        return referencia.isAfter(fechaLimite);
    }

    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
}
