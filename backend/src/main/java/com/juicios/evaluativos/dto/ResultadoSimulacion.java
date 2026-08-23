package com.juicios.evaluativos.dto;

public record ResultadoSimulacion(
    int avanceActual,
    int avanceEstimado,
    int incremento,
    long juiciosRecuperados,
    long aprendicesImpactados
) {}
