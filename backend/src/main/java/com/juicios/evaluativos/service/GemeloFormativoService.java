package com.juicios.evaluativos.service;

import com.juicios.evaluativos.dto.GemeloFormativo;
import com.juicios.evaluativos.dto.ResultadoSimulacion;
import com.juicios.evaluativos.dto.SolicitudSimulacion;
import com.juicios.evaluativos.repository.GemeloFormativoRepository;
import org.springframework.stereotype.Service;

@Service
public class GemeloFormativoService {
    private final GemeloFormativoRepository repository;

    public GemeloFormativoService(GemeloFormativoRepository repository) {
        this.repository = repository;
    }

    public GemeloFormativo obtener(Long fichaId) {
        return repository.obtener(fichaId);
    }

    public ResultadoSimulacion simular(SolicitudSimulacion solicitud) {
        return repository.simular(solicitud.fichaId(), solicitud.resultadosIds());
    }
}
