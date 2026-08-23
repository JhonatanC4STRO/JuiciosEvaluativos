package com.juicios.evaluativos.dto;

import com.juicios.evaluativos.entity.Ficha;
import com.juicios.evaluativos.entity.Programa;

public record FichaResponse(Long id, String numero, ProgramaResponse programa) {
    public static FichaResponse from(Ficha ficha) {
        Programa programa = ficha.getPrograma();
        return new FichaResponse(
            ficha.getId(),
            ficha.getNumero(),
            new ProgramaResponse(programa.getId(), programa.getCodigo(), programa.getNombre())
        );
    }

    public record ProgramaResponse(Long id, String codigo, String nombre) {}
}
