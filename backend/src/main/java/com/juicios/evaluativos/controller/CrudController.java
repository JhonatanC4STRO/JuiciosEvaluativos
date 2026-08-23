package com.juicios.evaluativos.controller;

import com.juicios.evaluativos.service.CrudService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

public abstract class CrudController<T> {
    private final CrudService<T> service;
    protected CrudController(CrudService<T> service) { this.service = service; }

    @GetMapping
    public List<T> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public T buscar(@PathVariable Long id) { return service.buscar(id); }

    @PostMapping
    public ResponseEntity<T> crear(@RequestBody T entity) { return ResponseEntity.status(HttpStatus.CREATED).body(service.guardar(entity)); }

    @PutMapping("/{id}")
    public T actualizar(@PathVariable Long id, @RequestBody T entity) { return service.guardar(entity); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) { service.eliminar(id); }
}
