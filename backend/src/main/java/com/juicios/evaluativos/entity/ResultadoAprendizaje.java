package com.juicios.evaluativos.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "resultados_aprendizaje")
public class ResultadoAprendizaje {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 30)
    private String codigo;
    @Column(nullable = false, length = 500)
    private String descripcion;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "competencia_id", nullable = false)
    private Competencia competencia;

    protected ResultadoAprendizaje() {}
    public ResultadoAprendizaje(String codigo, String descripcion, Competencia competencia) { this.codigo = codigo; this.descripcion = descripcion; this.competencia = competencia; }
    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public String getDescripcion() { return descripcion; }
    public Competencia getCompetencia() { return competencia; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public void setCompetencia(Competencia competencia) { this.competencia = competencia; }
}
