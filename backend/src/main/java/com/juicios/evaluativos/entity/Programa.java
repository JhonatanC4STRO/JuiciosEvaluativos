package com.juicios.evaluativos.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "programas")
public class Programa {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 30)
    private String codigo;
    @Column(nullable = false, length = 150)
    private String nombre;

    protected Programa() {}
    public Programa(String codigo, String nombre) { this.codigo = codigo; this.nombre = nombre; }
    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}
