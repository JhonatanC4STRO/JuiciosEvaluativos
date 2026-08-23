package com.juicios.evaluativos.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "fichas")
public class Ficha {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 30)
    private String numero;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "programa_id", nullable = false)
    private Programa programa;

    protected Ficha() {}
    public Ficha(String numero, Programa programa) { this.numero = numero; this.programa = programa; }
    public Long getId() { return id; }
    public String getNumero() { return numero; }
    public Programa getPrograma() { return programa; }
    public void setNumero(String numero) { this.numero = numero; }
    public void setPrograma(Programa programa) { this.programa = programa; }
}
