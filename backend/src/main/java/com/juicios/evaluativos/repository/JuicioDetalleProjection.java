package com.juicios.evaluativos.repository;

import java.time.LocalDate;

public interface JuicioDetalleProjection {
    String getCompetenciaCodigo();
    String getCompetencia();
    String getResultadoCodigo();
    String getResultado();
    String getEstado();
    LocalDate getFechaEvaluacion();
}
