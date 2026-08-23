package com.juicios.evaluativos.controller;

import com.juicios.evaluativos.dto.FichaResponse;
import com.juicios.evaluativos.entity.Ficha;
import com.juicios.evaluativos.service.FichaService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/fichas")
@CrossOrigin(origins = "http://localhost:5173")
public class FichaController {
    private final FichaService service;

    public FichaController(FichaService service) {
        this.service = service;
    }

    @GetMapping
    public List<FichaResponse> listar() {
        return service.listar().stream().map(FichaResponse::from).toList();
    }

    @GetMapping("/{id}")
    public FichaResponse buscar(@PathVariable Long id) {
        return FichaResponse.from(service.buscar(id));
    }

    @PostMapping
    public ResponseEntity<FichaResponse> crear(@RequestBody Ficha ficha) {
        return ResponseEntity.status(HttpStatus.CREATED).body(FichaResponse.from(service.guardar(ficha)));
    }

    @PutMapping("/{id}")
    public FichaResponse actualizar(@PathVariable Long id, @RequestBody Ficha ficha) {
        return FichaResponse.from(service.guardar(ficha));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
