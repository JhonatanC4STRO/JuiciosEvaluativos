package com.juicios.evaluativos.dto;

import jakarta.validation.constraints.NotNull;
import java.util.List;

public record SolicitudSimulacion(@NotNull Long fichaId, List<Long> resultadosIds) {}
