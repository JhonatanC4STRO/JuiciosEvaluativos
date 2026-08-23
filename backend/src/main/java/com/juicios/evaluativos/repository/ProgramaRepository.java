package com.juicios.evaluativos.repository;
import com.juicios.evaluativos.entity.Programa;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ProgramaRepository extends JpaRepository<Programa, Long> { java.util.Optional<Programa> findByCodigo(String codigo); }
