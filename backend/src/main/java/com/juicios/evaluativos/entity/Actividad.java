package com.juicios.evaluativos.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "actividades")
public class Actividad {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 200)
    private String nombre;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fase_id", nullable = false)
    private Fase fase;

    protected Actividad() {}
    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public Fase getFase() { return fase; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setFase(Fase fase) { this.fase = fase; }
}
