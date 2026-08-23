package com.juicios.evaluativos.controller;
import com.juicios.evaluativos.entity.Usuario;
import com.juicios.evaluativos.service.UsuarioService;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/usuarios") @CrossOrigin(origins = "http://localhost:5173")
public class UsuarioController extends CrudController<Usuario> { public UsuarioController(UsuarioService s) { super(s); } }
