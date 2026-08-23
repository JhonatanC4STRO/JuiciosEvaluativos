package com.juicios.evaluativos.repository;
import com.juicios.evaluativos.entity.Ficha;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
public interface FichaRepository extends JpaRepository<Ficha, Long> {
    @Override
    @EntityGraph(attributePaths = "programa")
    List<Ficha> findAll();

    @Override
    @EntityGraph(attributePaths = "programa")
    Optional<Ficha> findById(Long id);

    Optional<Ficha> findByNumero(String numero);
}
