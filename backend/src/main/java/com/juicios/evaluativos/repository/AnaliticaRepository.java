package com.juicios.evaluativos.repository;

import com.juicios.evaluativos.dto.AnaliticaFicha;
import com.juicios.evaluativos.dto.AnaliticaFicha.AprendizResultado;
import com.juicios.evaluativos.dto.AnaliticaFicha.CompetenciaAnalitica;
import com.juicios.evaluativos.dto.AnaliticaFicha.InstructorAnalitica;
import com.juicios.evaluativos.dto.AnaliticaFicha.RangoAvance;
import com.juicios.evaluativos.dto.AnaliticaFicha.ResultadoAnalitica;
import java.sql.Date;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AnaliticaRepository {
    private final JdbcTemplate jdbc;

    public AnaliticaRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public AnaliticaFicha obtener(Long fichaId) {
        Map<String, Object> resumen = jdbc.queryForMap("""
            SELECT f.id, f.numero, p.codigo, p.nombre,
                   COUNT(DISTINCT af.aprendiz_id) AS aprendices,
                   COUNT(DISTINCT af.aprendiz_id) FILTER (WHERE UPPER(a.estado) = 'EN FORMACION') AS activos,
                   COUNT(DISTINCT af.aprendiz_id) FILTER (WHERE UPPER(a.estado) <> 'EN FORMACION') AS no_activos,
                   COUNT(DISTINCT j.id) FILTER (WHERE j.estado = 'APROBADO') AS aprobados,
                   COUNT(DISTINCT j.id) FILTER (WHERE j.estado = 'PENDIENTE') AS pendientes
            FROM fichas f JOIN programas p ON p.id = f.programa_id
            LEFT JOIN aprendiz_ficha af ON af.ficha_id = f.id
            LEFT JOIN aprendices a ON a.id = af.aprendiz_id
            LEFT JOIN juicios_evaluativos j ON j.aprendiz_id = a.id
            WHERE f.id = ? GROUP BY f.id, f.numero, p.codigo, p.nombre
            """, fichaId);

        List<Map<String, Object>> filas = jdbc.queryForList("""
            SELECT c.id competencia_id, c.codigo competencia_codigo, c.nombre competencia_nombre,
                   r.id resultado_id, r.codigo resultado_codigo, r.descripcion,
                   COUNT(j.id) FILTER (WHERE j.estado = 'APROBADO') aprobados,
                   COUNT(j.id) FILTER (WHERE j.estado = 'PENDIENTE') pendientes,
                   COUNT(DISTINCT j.aprendiz_id) FILTER (WHERE j.estado = 'PENDIENTE') aprendices_pendientes
            FROM fichas f JOIN competencias c ON c.programa_id = f.programa_id
            JOIN resultados_aprendizaje r ON r.competencia_id = c.id
            LEFT JOIN juicios_evaluativos j ON j.resultado_aprendizaje_id = r.id
              AND EXISTS (SELECT 1 FROM aprendiz_ficha af WHERE af.aprendiz_id = j.aprendiz_id AND af.ficha_id = f.id)
            WHERE f.id = ?
            GROUP BY c.id, c.codigo, c.nombre, r.id, r.codigo, r.descripcion
            ORDER BY c.codigo, r.codigo
            """, fichaId);
        Map<Long, CompetenciaBuilder> mapa = new LinkedHashMap<>();
        for (Map<String, Object> fila : filas) {
            long competenciaId = number(fila.get("competencia_id"));
            var builder = mapa.computeIfAbsent(competenciaId, ignored -> new CompetenciaBuilder(
                competenciaId, text(fila.get("competencia_codigo")), text(fila.get("competencia_nombre"))));
            long aprobados = number(fila.get("aprobados"));
            long pendientes = number(fila.get("pendientes"));
            builder.resultados.add(new ResultadoAnalitica(
                number(fila.get("resultado_id")), text(fila.get("resultado_codigo")), text(fila.get("descripcion")),
                aprobados, pendientes, number(fila.get("aprendices_pendientes")), porcentaje(aprobados, pendientes)));
        }

        List<RangoAvance> distribucion = jdbc.query("""
            WITH avances AS (
              SELECT a.id, CASE WHEN COUNT(j.id) = 0 THEN 0
                ELSE ROUND(100.0 * COUNT(j.id) FILTER (WHERE j.estado='APROBADO') / COUNT(j.id)) END avance
              FROM aprendices a JOIN aprendiz_ficha af ON af.aprendiz_id=a.id AND af.ficha_id=?
              LEFT JOIN juicios_evaluativos j ON j.aprendiz_id=a.id GROUP BY a.id
            ), rangos(rango, orden, minimo, maximo) AS (VALUES
              ('0–20%',1,0,20),('21–40%',2,21,40),('41–60%',3,41,60),('61–80%',4,61,80),('81–100%',5,81,100))
            SELECT r.rango, COUNT(a.id) aprendices FROM rangos r LEFT JOIN avances a
              ON a.avance BETWEEN r.minimo AND r.maximo GROUP BY r.rango,r.orden ORDER BY r.orden
            """, (rs, row) -> new RangoAvance(rs.getString("rango"), rs.getLong("aprendices")), fichaId);

        List<InstructorAnalitica> instructores = jdbc.query("""
            SELECT j.funcionario_registro,
              COUNT(j.id) juicios, COUNT(j.id) FILTER (WHERE j.estado='APROBADO') aprobados,
              COUNT(j.id) FILTER (WHERE j.estado='PENDIENTE') pendientes,
              COUNT(DISTINCT j.aprendiz_id) aprendices,
              COUNT(DISTINCT j.aprendiz_id) FILTER (WHERE UPPER(a.estado)<>'EN FORMACION') no_activos,
              COUNT(DISTINCT j.aprendiz_id) FILTER (WHERE UPPER(a.estado) LIKE 'RETIRO%') retirados,
              COUNT(DISTINCT j.aprendiz_id) FILTER (WHERE UPPER(a.estado) LIKE 'TRASLAD%') trasladados
            FROM juicios_evaluativos j JOIN aprendices a ON a.id=j.aprendiz_id
            JOIN aprendiz_ficha af ON af.aprendiz_id=a.id AND af.ficha_id=?
            WHERE j.funcionario_registro IS NOT NULL AND BTRIM(j.funcionario_registro)<>''
            GROUP BY j.funcionario_registro ORDER BY juicios DESC, j.funcionario_registro
            """, (rs, row) -> new InstructorAnalitica(
                rs.getString("funcionario_registro"), rs.getLong("juicios"), rs.getLong("aprobados"),
                rs.getLong("pendientes"), rs.getLong("aprendices"), rs.getLong("no_activos"),
                rs.getLong("retirados"), rs.getLong("trasladados")), fichaId);

        long aprobados = number(resumen.get("aprobados"));
        long pendientes = number(resumen.get("pendientes"));
        return new AnaliticaFicha(number(resumen.get("id")), text(resumen.get("numero")),
            text(resumen.get("codigo")), text(resumen.get("nombre")), number(resumen.get("aprendices")),
            number(resumen.get("activos")), number(resumen.get("no_activos")), aprobados, pendientes,
            porcentaje(aprobados, pendientes), mapa.values().stream().map(CompetenciaBuilder::build).toList(),
            distribucion, instructores);
    }

    public List<AprendizResultado> aprendicesPorResultado(Long fichaId, Long resultadoId) {
        return jdbc.query("""
            SELECT a.id, a.documento, CONCAT_WS(' ', a.nombres, a.apellidos) nombre, a.estado estado_aprendiz,
                   j.estado estado_juicio, j.fecha_evaluacion, j.funcionario_registro
            FROM juicios_evaluativos j JOIN aprendices a ON a.id=j.aprendiz_id
            JOIN aprendiz_ficha af ON af.aprendiz_id=a.id AND af.ficha_id=?
            WHERE j.resultado_aprendizaje_id=?
            ORDER BY CASE WHEN j.estado='PENDIENTE' THEN 0 ELSE 1 END, nombre
            """, (rs, row) -> {
                Date fecha = rs.getDate("fecha_evaluacion");
                return new AprendizResultado(rs.getLong("id"), rs.getString("documento"), rs.getString("nombre"),
                    rs.getString("estado_aprendiz"), rs.getString("estado_juicio"),
                    fecha == null ? null : fecha.toLocalDate(), rs.getString("funcionario_registro"));
            }, fichaId, resultadoId);
    }

    private static long number(Object value) { return value == null ? 0 : ((Number) value).longValue(); }
    private static String text(Object value) { return value == null ? "" : value.toString(); }
    private static int porcentaje(long aprobados, long pendientes) {
        long total = aprobados + pendientes;
        return total == 0 ? 0 : (int) Math.round(100.0 * aprobados / total);
    }
    private static final class CompetenciaBuilder {
        final long id; final String codigo; final String nombre; final List<ResultadoAnalitica> resultados = new ArrayList<>();
        CompetenciaBuilder(long id, String codigo, String nombre) { this.id=id; this.codigo=codigo; this.nombre=nombre; }
        CompetenciaAnalitica build() { return new CompetenciaAnalitica(id, codigo, nombre, resultados); }
    }
}
