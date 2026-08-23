package com.juicios.evaluativos.service;
import com.juicios.evaluativos.entity.JuicioEvaluativo;
import com.juicios.evaluativos.repository.JuicioEvaluativoRepository;
import org.springframework.stereotype.Service;
@Service public class JuicioEvaluativoService extends CrudService<JuicioEvaluativo> { public JuicioEvaluativoService(JuicioEvaluativoRepository r) { super(r); } }
