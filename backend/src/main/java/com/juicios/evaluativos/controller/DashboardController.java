package com.juicios.evaluativos.controller;

import com.juicios.evaluativos.dto.DashboardResumen;
import com.juicios.evaluativos.repository.AprendizRepository;
import com.juicios.evaluativos.repository.JuicioEvaluativoRepository;
import com.juicios.evaluativos.repository.DashboardDataRepository;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "http://localhost:5173")
public class DashboardController {
    private final AprendizRepository aprendizRepository;
    private final JuicioEvaluativoRepository juicioRepository;
    private final DashboardDataRepository dashboardRepository;

    public DashboardController(AprendizRepository aprendizRepository, JuicioEvaluativoRepository juicioRepository, DashboardDataRepository dashboardRepository) {
        this.aprendizRepository = aprendizRepository;
        this.juicioRepository = juicioRepository;
        this.dashboardRepository = dashboardRepository;
    }

    @GetMapping("/resumen")
    public DashboardResumen resumen() {
        long total = juicioRepository.count();
        long aprobados = juicioRepository.countByEstado("APROBADO");
        long pendientes = juicioRepository.countByEstado("PENDIENTE");
        int avance = total == 0 ? 0 : (int) Math.round(aprobados * 100.0 / total);
        return new DashboardResumen(aprendizRepository.count(), total, aprobados, pendientes, avance);
    }

    @GetMapping("/competencias")
    public List<Map<String, Object>> competencias() { return dashboardRepository.porCompetencia(); }

    @GetMapping("/fases")
    public List<Map<String, Object>> fases() { return dashboardRepository.porFase(); }

    @GetMapping("/tendencia-mensual")
    public List<Map<String, Object>> tendenciaMensual() { return dashboardRepository.tendenciaMensual(); }
}
