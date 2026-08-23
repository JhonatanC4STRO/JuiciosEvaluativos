package com.juicios.evaluativos.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "juicios_evaluativos")
public class JuicioEvaluativo {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aprendiz_id", nullable = false)
    private Aprendiz aprendiz;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "resultado_aprendizaje_id", nullable = false)
    private ResultadoAprendizaje resultadoAprendizaje;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoJuicio estado;
    @Column(name = "fecha_evaluacion")
    private LocalDate fechaEvaluacion;
    @Column(name = "funcionario_registro", length = 220)
    private String funcionarioRegistro;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "importacion_id")
    private Importacion importacion;

    protected JuicioEvaluativo() {}
    public JuicioEvaluativo(Aprendiz aprendiz, ResultadoAprendizaje resultadoAprendizaje, EstadoJuicio estado) {
        this.aprendiz = aprendiz;
        this.resultadoAprendizaje = resultadoAprendizaje;
        this.estado = estado;
    }
    public Long getId() { return id; }
    public Aprendiz getAprendiz() { return aprendiz; }
    public ResultadoAprendizaje getResultadoAprendizaje() { return resultadoAprendizaje; }
    public EstadoJuicio getEstado() { return estado; }
    public LocalDate getFechaEvaluacion() { return fechaEvaluacion; }
    public String getFuncionarioRegistro() { return funcionarioRegistro; }
    public Importacion getImportacion() { return importacion; }
    public void setAprendiz(Aprendiz aprendiz) { this.aprendiz = aprendiz; }
    public void setResultadoAprendizaje(ResultadoAprendizaje resultadoAprendizaje) { this.resultadoAprendizaje = resultadoAprendizaje; }
    public void setEstado(EstadoJuicio estado) { this.estado = estado; }
    public void setFechaEvaluacion(LocalDate fechaEvaluacion) { this.fechaEvaluacion = fechaEvaluacion; }
    public void setFuncionarioRegistro(String funcionarioRegistro) { this.funcionarioRegistro = funcionarioRegistro; }
    public void setImportacion(Importacion importacion) { this.importacion = importacion; }
}
