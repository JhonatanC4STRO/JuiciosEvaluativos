package com.juicios.evaluativos.dto;

import java.util.List;

public record AprendizDetalle(
        Long id,
        String documento,
        String nombre,
        String ficha,
        String estado,
        int aprobados,
        int pendientes,
        int avance,
        List<JuicioDetalle> juicios) {
}
