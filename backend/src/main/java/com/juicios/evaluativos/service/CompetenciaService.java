package com.juicios.evaluativos.service;
import com.juicios.evaluativos.entity.Competencia;
import com.juicios.evaluativos.repository.CompetenciaRepository;
import com.juicios.evaluativos.repository.CompetenciaResumen;
import java.util.List;
import org.springframework.stereotype.Service;
@Service
public class CompetenciaService extends CrudService<Competencia> {
    private final CompetenciaRepository repository;

    public CompetenciaService(CompetenciaRepository repository) {
        super(repository);
        this.repository = repository;
    }

    public List<CompetenciaResumen> listarResumen() { return repository.listarResumen(); }
}
