package com.juicios.evaluativos.dto;

import java.util.List;

public record GemeloFormativo(
    Long fichaId,
    String fichaNumero,
    Long programaId,
    String programaCodigo,
    String programaNombre,
    long aprendices,
    long aprobados,
    long pendientes,
    int avance,
    List<CompetenciaNodo> competencias
) {
    public record CompetenciaNodo(
        Long id,
        String codigo,
        String nombre,
        long aprobados,
        long pendientes,
        int avance,
        List<ResultadoNodo> resultados
    ) {}

    public record ResultadoNodo(
        Long id,
        String codigo,
        String descripcion,
        long aprobados,
        long pendientes,
        int avance
    ) {}
}
