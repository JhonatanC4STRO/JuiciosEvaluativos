package com.juicios.evaluativos.repository;

public interface AprendizDetalleResumen {
    Long getId();
    String getDocumento();
    String getNombre();
    String getFicha();
    String getEstado();
    Integer getAprobados();
    Integer getPendientes();
    Integer getAvance();
}
