package com.juicios.evaluativos.service;
import com.juicios.evaluativos.repository.AprendizRepository;
import com.juicios.evaluativos.repository.AprendizResumen;
import com.juicios.evaluativos.repository.AprendizDetalleResumen;
import com.juicios.evaluativos.repository.JuicioDetalleProjection;
import com.juicios.evaluativos.dto.AprendizDetalle;
import com.juicios.evaluativos.dto.JuicioDetalle;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
@Service public class AprendizService {
    private final AprendizRepository repository;
    public AprendizService(AprendizRepository repository) { this.repository = repository; }
    public List<AprendizResumen> listarResumen(String search) { return repository.buscarResumen(search == null ? "" : search.trim()); }
    public AprendizDetalle detalle(Long id) {
        AprendizDetalleResumen summary = repository.buscarDetalle(id)
                .orElseThrow(() -> new IllegalArgumentException("Aprendiz no encontrado: " + id));
        List<JuicioDetalle> juicios = repository.listarJuicios(id).stream()
                .map(this::toJuicioDetalle)
                .collect(Collectors.toList());
        return new AprendizDetalle(summary.getId(), summary.getDocumento(), summary.getNombre(), summary.getFicha(), summary.getEstado(),
                value(summary.getAprobados()), value(summary.getPendientes()), value(summary.getAvance()), juicios);
    }

    private JuicioDetalle toJuicioDetalle(JuicioDetalleProjection item) {
        return new JuicioDetalle(item.getCompetenciaCodigo(), item.getCompetencia(),
                item.getResultadoCodigo(), item.getResultado(), item.getEstado(),
                item.getFechaEvaluacion() == null ? null : item.getFechaEvaluacion().toString());
    }

    private int value(Integer value) { return value == null ? 0 : value; }
}
