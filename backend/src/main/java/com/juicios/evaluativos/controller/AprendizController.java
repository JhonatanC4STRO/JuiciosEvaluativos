package com.juicios.evaluativos.controller;

import com.juicios.evaluativos.repository.AprendizResumen;
import com.juicios.evaluativos.dto.AprendizDetalle;
import com.juicios.evaluativos.service.AprendizService;
import java.util.List;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/aprendices")
@CrossOrigin(origins = "http://localhost:5173")
public class AprendizController {

    private final AprendizService service;

    public AprendizController(AprendizService service) {
        this.service = service;
    }

    @GetMapping
    public List<AprendizResumen> listar(@RequestParam(defaultValue = "") String search) {
        return service.listarResumen(search);
    }

    @GetMapping("/{id}/detalle")
    public AprendizDetalle detalle(@PathVariable Long id) {
        return service.detalle(id);
    }
}
