package com.juicios.evaluativos.repository;

public interface ResultadoAprendizajeResumen {
    Long getId();
    String getCodigo();
    String getDescripcion();
    String getCompetenciaCodigo();
    String getCompetencia();
    String getPrograma();
    Integer getJuicios();
    Integer getAprobados();
    Integer getAvance();
}
