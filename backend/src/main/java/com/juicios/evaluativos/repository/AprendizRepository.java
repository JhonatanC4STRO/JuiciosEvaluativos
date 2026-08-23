package com.juicios.evaluativos.repository;

import com.juicios.evaluativos.entity.Aprendiz;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AprendizRepository extends JpaRepository<Aprendiz, Long> {

    boolean existsByDocumento(String documento);
    Optional<Aprendiz> findByDocumento(String documento);

    @Query(value = """
        SELECT a.id AS id, a.documento AS documento,
               CONCAT(a.nombres, ' ', a.apellidos) AS nombre,
               COALESCE(STRING_AGG(DISTINCT f.numero, ', '), '') AS ficha,
               a.estado AS estado,
               COUNT(j.id) FILTER (WHERE j.estado = 'APROBADO')::int AS aprobados,
               COUNT(j.id) FILTER (WHERE j.estado = 'PENDIENTE')::int AS pendientes,
               CASE WHEN COUNT(j.id) = 0 THEN 0
                    ELSE ROUND((COUNT(j.id) FILTER (WHERE j.estado = 'APROBADO')) * 100.0 / COUNT(j.id))::int
               END AS avance
        FROM aprendices a
        LEFT JOIN aprendiz_ficha af ON af.aprendiz_id = a.id
        LEFT JOIN fichas f ON f.id = af.ficha_id
        LEFT JOIN juicios_evaluativos j ON j.aprendiz_id = a.id
        WHERE a.id = :id
        GROUP BY a.id, a.documento, a.nombres, a.apellidos, a.estado
        """, nativeQuery = true)
    Optional<AprendizDetalleResumen> buscarDetalle(@Param("id") Long id);

    @Query(value = """
        SELECT c.codigo AS competenciaCodigo, c.nombre AS competencia,
               r.codigo AS resultadoCodigo, r.descripcion AS resultado,
               j.estado AS estado, j.fecha_evaluacion AS fechaEvaluacion
        FROM juicios_evaluativos j
        JOIN resultados_aprendizaje r ON r.id = j.resultado_aprendizaje_id
        JOIN competencias c ON c.id = r.competencia_id
        WHERE j.aprendiz_id = :id
        ORDER BY c.nombre, r.codigo
        """, nativeQuery = true)
    List<JuicioDetalleProjection> listarJuicios(@Param("id") Long id);

    @Query(value = """
        SELECT a.id AS id,
               a.documento AS documento,
               CONCAT(a.nombres, ' ', a.apellidos) AS nombre,
               COALESCE(STRING_AGG(DISTINCT f.numero, ', '), '') AS ficha,
               a.estado AS estado,
               COUNT(j.id) FILTER (WHERE j.estado = 'APROBADO')::int AS aprobados,
               COUNT(j.id) FILTER (WHERE j.estado = 'PENDIENTE')::int AS pendientes,
               CASE WHEN COUNT(j.id) = 0 THEN 0
                    ELSE ROUND((COUNT(j.id) FILTER (WHERE j.estado = 'APROBADO')) * 100.0 / COUNT(j.id))::int
               END AS avance
        FROM aprendices a
        LEFT JOIN aprendiz_ficha af ON af.aprendiz_id = a.id
        LEFT JOIN fichas f ON f.id = af.ficha_id
        LEFT JOIN juicios_evaluativos j ON j.aprendiz_id = a.id
        WHERE (:search = '' OR LOWER(CONCAT(a.nombres, ' ', a.apellidos, ' ', a.documento)) LIKE LOWER(CONCAT('%', :search, '%')))
        GROUP BY a.id, a.documento, a.nombres, a.apellidos, a.estado
        ORDER BY a.apellidos, a.nombres
        """, nativeQuery = true)
    List<AprendizResumen> buscarResumen(@Param("search") String search);
}
