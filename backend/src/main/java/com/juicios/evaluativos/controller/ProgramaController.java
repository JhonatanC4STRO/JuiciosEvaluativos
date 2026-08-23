package com.juicios.evaluativos.controller;
import com.juicios.evaluativos.entity.Programa;
import com.juicios.evaluativos.service.ProgramaService;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/programas") @CrossOrigin(origins = "http://localhost:5173")
public class ProgramaController extends CrudController<Programa> { public ProgramaController(ProgramaService s) { super(s); } }
