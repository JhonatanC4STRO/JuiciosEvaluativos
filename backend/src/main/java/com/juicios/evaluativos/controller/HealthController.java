package com.juicios.evaluativos.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class HealthController {

    @GetMapping("/salud")
    public Map<String, String> salud() {
        return Map.of("estado", "activo", "servicio", "juicios-evaluativos-api");
    }
}
