package com.juicios.evaluativos.controller;

import com.juicios.evaluativos.dto.GemeloFormativo;
import com.juicios.evaluativos.dto.ResultadoSimulacion;
import com.juicios.evaluativos.dto.SolicitudSimulacion;
import com.juicios.evaluativos.service.GemeloFormativoService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/gemelo")
public class GemeloFormativoController {
    private final GemeloFormativoService service;

    public GemeloFormativoController(GemeloFormativoService service) {
        this.service = service;
    }

    @GetMapping("/fichas/{fichaId}")
    public GemeloFormativo obtener(@PathVariable Long fichaId) {
        return service.obtener(fichaId);
    }

    @PostMapping("/simular")
    public ResultadoSimulacion simular(@Valid @RequestBody SolicitudSimulacion solicitud) {
        return service.simular(solicitud);
    }
}
