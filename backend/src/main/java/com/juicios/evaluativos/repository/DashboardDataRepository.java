package com.juicios.evaluativos.repository;

import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class DashboardDataRepository {
    private final JdbcTemplate jdbc;

    public DashboardDataRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public List<Map<String, Object>> porCompetencia() {
        return jdbc.queryForList("""
            SELECT c.nombre,
                   COUNT(j.id) FILTER (WHERE j.estado = 'APROBADO') AS aprobados,
                   COUNT(j.id) FILTER (WHERE j.estado = 'PENDIENTE') AS pendientes,
                   COUNT(j.id) AS total,
                   CASE WHEN COUNT(j.id) = 0 THEN 0
                        ELSE ROUND(COUNT(j.id) FILTER (WHERE j.estado = 'APROBADO') * 100.0 / COUNT(j.id))::int END AS avance
            FROM competencias c
            LEFT JOIN resultados_aprendizaje r ON r.competencia_id = c.id
            LEFT JOIN juicios_evaluativos j ON j.resultado_aprendizaje_id = r.id
            GROUP BY c.id, c.nombre
            ORDER BY c.nombre
            """);
    }

    public List<Map<String, Object>> porFase() {
        return jdbc.queryForList("""
            SELECT f.nombre,
                   COUNT(DISTINCT r.id) AS resultados,
                   COUNT(DISTINCT j.id) FILTER (WHERE j.estado = 'APROBADO') AS aprobados,
                   COUNT(DISTINCT j.id) FILTER (WHERE j.estado = 'PENDIENTE') AS pendientes,
                   CASE WHEN COUNT(DISTINCT j.id) = 0 THEN 0
                        ELSE ROUND(COUNT(DISTINCT j.id) FILTER (WHERE j.estado = 'APROBADO') * 100.0 / COUNT(DISTINCT j.id))::int END AS avance
            FROM fases f
            LEFT JOIN actividades a ON a.fase_id = f.id
            LEFT JOIN actividad_resultado ar ON ar.actividad_id = a.id
            LEFT JOIN resultados_aprendizaje r ON r.id = ar.resultado_aprendizaje_id
            LEFT JOIN juicios_evaluativos j ON j.resultado_aprendizaje_id = r.id
            GROUP BY f.id, f.nombre, f.orden
            ORDER BY f.orden
            """);
    }

    public List<Map<String, Object>> tendenciaMensual() {
        return jdbc.queryForList("""
            SELECT TO_CHAR(DATE_TRUNC('month', fecha_evaluacion), 'YYYY-MM') AS mes,
                   COUNT(*) FILTER (WHERE estado = 'APROBADO') AS aprobados,
                   COUNT(*) FILTER (WHERE estado = 'PENDIENTE') AS pendientes,
                   COUNT(*) AS total
            FROM juicios_evaluativos
            WHERE fecha_evaluacion IS NOT NULL
            GROUP BY DATE_TRUNC('month', fecha_evaluacion)
            ORDER BY DATE_TRUNC('month', fecha_evaluacion)
            """);
    }
}
