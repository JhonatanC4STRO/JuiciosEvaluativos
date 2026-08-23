package com.juicios.evaluativos.controller;
import com.juicios.evaluativos.entity.Actividad;
import com.juicios.evaluativos.service.ActividadService;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/actividades") @CrossOrigin(origins = "http://localhost:5173")
public class ActividadController extends CrudController<Actividad> { public ActividadController(ActividadService s) { super(s); } }
