package com.juicios.evaluativos.repository;

import com.juicios.evaluativos.dto.GemeloFormativo;
import com.juicios.evaluativos.dto.GemeloFormativo.CompetenciaNodo;
import com.juicios.evaluativos.dto.GemeloFormativo.ResultadoNodo;
import com.juicios.evaluativos.dto.ResultadoSimulacion;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class GemeloFormativoRepository {
    private final JdbcTemplate jdbc;

    public GemeloFormativoRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public GemeloFormativo obtener(Long fichaId) {
        Map<String, Object> ficha = jdbc.queryForMap("""
            SELECT f.id AS ficha_id, f.numero AS ficha_numero,
                   p.id AS programa_id, p.codigo AS programa_codigo, p.nombre AS programa_nombre,
                   COUNT(DISTINCT af.aprendiz_id) AS aprendices
            FROM fichas f
            JOIN programas p ON p.id = f.programa_id
            LEFT JOIN aprendiz_ficha af ON af.ficha_id = f.id
            WHERE f.id = ?
            GROUP BY f.id, f.numero, p.id, p.codigo, p.nombre
            """, fichaId);

        List<Map<String, Object>> filas = jdbc.queryForList("""
            SELECT c.id AS competencia_id, c.codigo AS competencia_codigo, c.nombre AS competencia_nombre,
                   r.id AS resultado_id, r.codigo AS resultado_codigo, r.descripcion AS resultado_descripcion,
                   COUNT(j.id) FILTER (WHERE j.estado = 'APROBADO') AS aprobados,
                   COUNT(j.id) FILTER (WHERE j.estado = 'PENDIENTE') AS pendientes
            FROM competencias c
            JOIN fichas f ON f.programa_id = c.programa_id AND f.id = ?
            LEFT JOIN resultados_aprendizaje r ON r.competencia_id = c.id
            LEFT JOIN juicios_evaluativos j ON j.resultado_aprendizaje_id = r.id
                AND EXISTS (
                    SELECT 1 FROM aprendiz_ficha af
                    WHERE af.aprendiz_id = j.aprendiz_id AND af.ficha_id = f.id
                )
            GROUP BY c.id, c.codigo, c.nombre, r.id, r.codigo, r.descripcion
            ORDER BY c.codigo, r.codigo
            """, fichaId);

        Map<Long, CompetenciaBuilder> competenciaMap = new LinkedHashMap<>();
        long totalAprobados = 0;
        long totalPendientes = 0;
        for (Map<String, Object> fila : filas) {
            Long competenciaId = numero(fila.get("competencia_id")).longValue();
            CompetenciaBuilder competencia = competenciaMap.computeIfAbsent(competenciaId, ignored ->
                new CompetenciaBuilder(
                    competenciaId,
                    (String) fila.get("competencia_codigo"),
                    (String) fila.get("competencia_nombre")
                ));
            if (fila.get("resultado_id") != null) {
                long aprobados = numero(fila.get("aprobados")).longValue();
                long pendientes = numero(fila.get("pendientes")).longValue();
                competencia.agregar(new ResultadoNodo(
                    numero(fila.get("resultado_id")).longValue(),
                    (String) fila.get("resultado_codigo"),
                    (String) fila.get("resultado_descripcion"),
                    aprobados,
                    pendientes,
                    porcentaje(aprobados, pendientes)
                ));
                totalAprobados += aprobados;
                totalPendientes += pendientes;
            }
        }

        List<CompetenciaNodo> competencias = competenciaMap.values().stream()
            .map(CompetenciaBuilder::construir)
            .toList();
        return new GemeloFormativo(
            numero(ficha.get("ficha_id")).longValue(),
            (String) ficha.get("ficha_numero"),
            numero(ficha.get("programa_id")).longValue(),
            (String) ficha.get("programa_codigo"),
            (String) ficha.get("programa_nombre"),
            numero(ficha.get("aprendices")).longValue(),
            totalAprobados,
            totalPendientes,
            porcentaje(totalAprobados, totalPendientes),
            competencias
        );
    }

    public ResultadoSimulacion simular(Long fichaId, List<Long> resultadosIds) {
        Map<String, Object> actual = jdbc.queryForMap("""
            SELECT COUNT(j.id) FILTER (WHERE j.estado = 'APROBADO') AS aprobados,
                   COUNT(j.id) FILTER (WHERE j.estado = 'PENDIENTE') AS pendientes
            FROM juicios_evaluativos j
            JOIN aprendiz_ficha af ON af.aprendiz_id = j.aprendiz_id AND af.ficha_id = ?
            """, fichaId);
        long aprobados = numero(actual.get("aprobados")).longValue();
        long pendientes = numero(actual.get("pendientes")).longValue();
        int avanceActual = porcentaje(aprobados, pendientes);
        if (resultadosIds == null || resultadosIds.isEmpty()) {
            return new ResultadoSimulacion(avanceActual, avanceActual, 0, 0, 0);
        }

        String marcadores = String.join(",", java.util.Collections.nCopies(resultadosIds.size(), "?"));
        List<Object> parametros = new ArrayList<>();
        parametros.add(fichaId);
        parametros.addAll(resultadosIds);
        String impactoSql = """
            SELECT COUNT(j.id) AS recuperados, COUNT(DISTINCT j.aprendiz_id) AS aprendices
            FROM juicios_evaluativos j
            JOIN aprendiz_ficha af ON af.aprendiz_id = j.aprendiz_id AND af.ficha_id = ?
            JOIN resultados_aprendizaje r ON r.id = j.resultado_aprendizaje_id
            JOIN competencias c ON c.id = r.competencia_id
            JOIN fichas f ON f.programa_id = c.programa_id AND f.id = af.ficha_id
            WHERE j.estado = 'PENDIENTE' AND r.id IN (%s)
            """.formatted(marcadores);
        Map<String, Object> impacto = jdbc.queryForMap(impactoSql, parametros.toArray());
        long recuperados = numero(impacto.get("recuperados")).longValue();
        long aprendices = numero(impacto.get("aprendices")).longValue();
        int estimado = porcentaje(aprobados + recuperados, pendientes - recuperados);
        return new ResultadoSimulacion(avanceActual, estimado, estimado - avanceActual, recuperados, aprendices);
    }

    private static Number numero(Object value) {
        return value == null ? 0 : (Number) value;
    }

    private static int porcentaje(long aprobados, long pendientes) {
        long total = aprobados + pendientes;
        return total == 0 ? 0 : (int) Math.round(aprobados * 100.0 / total);
    }

    private static final class CompetenciaBuilder {
        private final Long id;
        private final String codigo;
        private final String nombre;
        private final List<ResultadoNodo> resultados = new ArrayList<>();

        private CompetenciaBuilder(Long id, String codigo, String nombre) {
            this.id = id;
            this.codigo = codigo;
            this.nombre = nombre;
        }

        private void agregar(ResultadoNodo resultado) {
            resultados.add(resultado);
        }

        private CompetenciaNodo construir() {
            long aprobados = resultados.stream().mapToLong(ResultadoNodo::aprobados).sum();
            long pendientes = resultados.stream().mapToLong(ResultadoNodo::pendientes).sum();
            return new CompetenciaNodo(id, codigo, nombre, aprobados, pendientes, porcentaje(aprobados, pendientes), resultados);
        }
    }
}
