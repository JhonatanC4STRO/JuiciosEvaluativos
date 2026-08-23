package com.juicios.evaluativos.repository;

public interface AprendizResumen {
    Long getId();
    String getDocumento();
    String getNombre();
    String getFicha();
    String getEstado();
    Integer getAprobados();
    Integer getPendientes();
    Integer getAvance();
}
