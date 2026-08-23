package com.juicios.evaluativos.repository;
import com.juicios.evaluativos.entity.JuicioEvaluativo;
import org.springframework.data.jpa.repository.JpaRepository;
public interface JuicioEvaluativoRepository extends JpaRepository<JuicioEvaluativo, Long> {
    boolean existsByAprendizDocumentoAndResultadoAprendizajeCodigo(String documento, String codigo);
    java.util.Optional<JuicioEvaluativo> findByAprendizDocumentoAndResultadoAprendizajeCodigo(String documento, String codigo);
    @org.springframework.data.jpa.repository.Query(value = "SELECT COUNT(*) FROM juicios_evaluativos WHERE estado = :estado", nativeQuery = true)
    long countByEstado(@org.springframework.data.repository.query.Param("estado") String estado);
}
