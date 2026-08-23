package com.juicios.evaluativos.controller;
import com.juicios.evaluativos.entity.Competencia;
import com.juicios.evaluativos.service.CompetenciaService;
import com.juicios.evaluativos.repository.CompetenciaResumen;
import java.util.List;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/competencias") @CrossOrigin(origins = "http://localhost:5173")
public class CompetenciaController extends CrudController<Competencia> {
    private final CompetenciaService service;

    public CompetenciaController(CompetenciaService service) {
        super(service);
        this.service = service;
    }

    @GetMapping("/resumen")
    public List<CompetenciaResumen> resumen() { return service.listarResumen(); }
}
