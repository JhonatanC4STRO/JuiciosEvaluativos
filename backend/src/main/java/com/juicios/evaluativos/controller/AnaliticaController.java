package com.juicios.evaluativos.controller;

import com.juicios.evaluativos.dto.AnaliticaFicha;
import com.juicios.evaluativos.dto.AnaliticaFicha.AprendizResultado;
import com.juicios.evaluativos.service.AnaliticaService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/analitica")
@CrossOrigin(origins = "http://localhost:5173")
public class AnaliticaController {
    private final AnaliticaService service;
    public AnaliticaController(AnaliticaService service) { this.service = service; }
    @GetMapping("/fichas/{fichaId}")
    public AnaliticaFicha obtener(@PathVariable Long fichaId) { return service.obtener(fichaId); }
    @GetMapping("/fichas/{fichaId}/resultados/{resultadoId}/aprendices")
    public List<AprendizResultado> aprendices(@PathVariable Long fichaId, @PathVariable Long resultadoId) {
        return service.aprendicesPorResultado(fichaId, resultadoId);
    }
}
