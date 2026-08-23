package com.juicios.evaluativos.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "fases")
public class Fase {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 100)
    private String nombre;
    @Column(nullable = false)
    private Integer orden;

    protected Fase() {}
    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public Integer getOrden() { return orden; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setOrden(Integer orden) { this.orden = orden; }
}
