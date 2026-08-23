package com.juicios.evaluativos.repository;
import com.juicios.evaluativos.entity.Competencia;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CompetenciaRepository extends JpaRepository<Competencia, Long> {
    java.util.Optional<Competencia> findByCodigo(String codigo);

    @Query(value = """
        SELECT c.codigo AS codigo,
               c.nombre AS nombre,
               p.codigo AS programa,
               COUNT(DISTINCT r.id)::int AS resultados,
               COUNT(DISTINCT j.aprendiz_id)::int AS aprendices,
               CASE WHEN COUNT(j.id) = 0 THEN 0
                    ELSE ROUND(COUNT(j.id) FILTER (WHERE j.estado = 'APROBADO') * 100.0 / COUNT(j.id))::int
               END AS aprobacion
        FROM competencias c
        JOIN programas p ON p.id = c.programa_id
        LEFT JOIN resultados_aprendizaje r ON r.competencia_id = c.id
        LEFT JOIN juicios_evaluativos j ON j.resultado_aprendizaje_id = r.id
        GROUP BY c.id, c.codigo, c.nombre, p.codigo
        ORDER BY c.codigo
        """, nativeQuery = true)
    List<CompetenciaResumen> listarResumen();
}
