package com.juicios.evaluativos.dto;

public record JuicioDetalle(
        String competenciaCodigo,
        String competencia,
        String resultadoCodigo,
        String resultado,
        String estado,
        String fechaEvaluacion) {
}
