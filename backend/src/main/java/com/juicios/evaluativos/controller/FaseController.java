package com.juicios.evaluativos.controller;
import com.juicios.evaluativos.entity.Fase;
import com.juicios.evaluativos.service.FaseService;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/fases") @CrossOrigin(origins = "http://localhost:5173")
public class FaseController extends CrudController<Fase> { public FaseController(FaseService s) { super(s); } }
