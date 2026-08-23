package com.juicios.evaluativos.controller;
import com.juicios.evaluativos.entity.Rol;
import com.juicios.evaluativos.service.RolService;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/roles") @CrossOrigin(origins = "http://localhost:5173")
public class RolController extends CrudController<Rol> { public RolController(RolService s) { super(s); } }
