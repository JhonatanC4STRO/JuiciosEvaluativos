package com.juicios.evaluativos.service;
import com.juicios.evaluativos.entity.ResultadoAprendizaje;
import com.juicios.evaluativos.repository.ResultadoAprendizajeRepository;
import com.juicios.evaluativos.repository.ResultadoAprendizajeResumen;
import java.util.List;
import org.springframework.stereotype.Service;
@Service
public class ResultadoAprendizajeService extends CrudService<ResultadoAprendizaje> {
    private final ResultadoAprendizajeRepository repository;

    public ResultadoAprendizajeService(ResultadoAprendizajeRepository repository) {
        super(repository);
        this.repository = repository;
    }

    public List<ResultadoAprendizajeResumen> listarResumen() { return repository.listarResumen(); }
}
