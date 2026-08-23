package com.juicios.evaluativos.repository;
import com.juicios.evaluativos.entity.ResultadoAprendizaje;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
public interface ResultadoAprendizajeRepository extends JpaRepository<ResultadoAprendizaje, Long> {
    boolean existsByCodigo(String codigo);
    java.util.Optional<ResultadoAprendizaje> findByCodigo(String codigo);

    @Query(value = """
        SELECT r.id AS id,
               r.codigo AS codigo,
               r.descripcion AS descripcion,
               c.codigo AS competenciaCodigo,
               c.nombre AS competencia,
               p.codigo AS programa,
               COUNT(j.id)::int AS juicios,
               COUNT(j.id) FILTER (WHERE j.estado = 'APROBADO')::int AS aprobados,
               CASE WHEN COUNT(j.id) = 0 THEN 0
                    ELSE ROUND(COUNT(j.id) FILTER (WHERE j.estado = 'APROBADO') * 100.0 / COUNT(j.id))::int
               END AS avance
        FROM resultados_aprendizaje r
        JOIN competencias c ON c.id = r.competencia_id
        JOIN programas p ON p.id = c.programa_id
        LEFT JOIN juicios_evaluativos j ON j.resultado_aprendizaje_id = r.id
        GROUP BY r.id, r.codigo, r.descripcion, c.codigo, c.nombre, p.codigo
        ORDER BY c.codigo, r.codigo
        """, nativeQuery = true)
    List<ResultadoAprendizajeResumen> listarResumen();
}
