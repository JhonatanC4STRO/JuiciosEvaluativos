package com.juicios.evaluativos.service;

import com.juicios.evaluativos.dto.AnaliticaFicha;
import com.juicios.evaluativos.dto.AnaliticaFicha.AprendizResultado;
import com.juicios.evaluativos.repository.AnaliticaRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AnaliticaService {
    private final AnaliticaRepository repository;
    public AnaliticaService(AnaliticaRepository repository) { this.repository = repository; }
    public AnaliticaFicha obtener(Long fichaId) { return repository.obtener(fichaId); }
    public List<AprendizResultado> aprendicesPorResultado(Long fichaId, Long resultadoId) {
        return repository.aprendicesPorResultado(fichaId, resultadoId);
    }
}
