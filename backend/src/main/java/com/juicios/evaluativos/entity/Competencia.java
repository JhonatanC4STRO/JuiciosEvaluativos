package com.juicios.evaluativos.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "competencias")
public class Competencia {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 30)
    private String codigo;
    @Column(nullable = false, length = 200)
    private String nombre;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "programa_id", nullable = false)
    private Programa programa;

    protected Competencia() {}
    public Competencia(String codigo, String nombre, Programa programa) { this.codigo = codigo; this.nombre = nombre; this.programa = programa; }
    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public Programa getPrograma() { return programa; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setPrograma(Programa programa) { this.programa = programa; }
}
