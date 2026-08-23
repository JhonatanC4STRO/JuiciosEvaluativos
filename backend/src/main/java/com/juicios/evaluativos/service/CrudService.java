package com.juicios.evaluativos.service;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public abstract class CrudService<T> {
    private final JpaRepository<T, Long> repository;
    protected CrudService(JpaRepository<T, Long> repository) { this.repository = repository; }
    public List<T> listar() { return repository.findAll(); }
    public T buscar(Long id) { return repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Registro no encontrado: " + id)); }
    public T guardar(T entity) { return repository.save(entity); }
    public void eliminar(Long id) { repository.deleteById(id); }
}
