package com.juicios.evaluativos.controller;
import com.juicios.evaluativos.entity.JuicioEvaluativo;
import com.juicios.evaluativos.service.JuicioEvaluativoService;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/juicios") @CrossOrigin(origins = "http://localhost:5173")
public class JuicioEvaluativoController extends CrudController<JuicioEvaluativo> { public JuicioEvaluativoController(JuicioEvaluativoService s) { super(s); } }
