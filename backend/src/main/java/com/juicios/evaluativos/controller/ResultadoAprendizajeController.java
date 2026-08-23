package com.juicios.evaluativos.controller;
import com.juicios.evaluativos.entity.ResultadoAprendizaje;
import com.juicios.evaluativos.service.ResultadoAprendizajeService;
import com.juicios.evaluativos.repository.ResultadoAprendizajeResumen;
import java.util.List;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/resultados-aprendizaje") @CrossOrigin(origins = "http://localhost:5173")
public class ResultadoAprendizajeController extends CrudController<ResultadoAprendizaje> {
    private final ResultadoAprendizajeService service;

    public ResultadoAprendizajeController(ResultadoAprendizajeService service) {
        super(service);
        this.service = service;
    }

    @GetMapping("/resumen")
    public List<ResultadoAprendizajeResumen> resumen() { return service.listarResumen(); }
}
