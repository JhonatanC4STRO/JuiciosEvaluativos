package com.juicios.evaluativos.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "importaciones")
public class Importacion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "nombre_archivo", nullable = false, length = 255)
    private String nombreArchivo;
    @Column(nullable = false)
    private LocalDateTime fecha = LocalDateTime.now();

    protected Importacion() {}
    public Importacion(String nombreArchivo) { this.nombreArchivo = nombreArchivo; }
    public Long getId() { return id; }
    public String getNombreArchivo() { return nombreArchivo; }
    public LocalDateTime getFecha() { return fecha; }
    public void setNombreArchivo(String nombreArchivo) { this.nombreArchivo = nombreArchivo; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
}
