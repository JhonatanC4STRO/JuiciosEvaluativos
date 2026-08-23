package com.juicios.evaluativos.dto;

import java.time.LocalDate;
import java.util.List;

public record AnaliticaFicha(
    Long fichaId, String fichaNumero, String programaCodigo, String programaNombre,
    long aprendices, long activos, long noActivos, long aprobados, long pendientes, int avance,
    List<CompetenciaAnalitica> competencias, List<RangoAvance> distribucion,
    List<InstructorAnalitica> instructores
) {
    public record CompetenciaAnalitica(Long id, String codigo, String nombre, List<ResultadoAnalitica> resultados) {}
    public record ResultadoAnalitica(
        Long id, String codigo, String descripcion, long aprobados, long pendientes,
        long aprendicesPendientes, int avance
    ) {}
    public record RangoAvance(String rango, long aprendices) {}
    public record InstructorAnalitica(
        String funcionario, long juiciosRegistrados, long aprobados, long pendientes,
        long aprendicesEvaluados, long aprendicesNoActivos, long retirados, long trasladados
    ) {}
    public record AprendizResultado(
        Long id, String documento, String nombre, String estadoAprendiz, String estadoJuicio,
        LocalDate fechaEvaluacion, String funcionarioRegistro
    ) {}
}
