package com.juicios.evaluativos.dto;

import java.util.List;

public record ResultadoImportacion(
        TipoImportacion tipo,
        int totalFilas,
        int filasValidas,
        int filasConError,
        List<ErrorImportacion> errores) {
}
