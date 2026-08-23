package com.juicios.evaluativos.service;
import com.juicios.evaluativos.entity.Fase;
import com.juicios.evaluativos.repository.FaseRepository;
import org.springframework.stereotype.Service;
@Service public class FaseService extends CrudService<Fase> { public FaseService(FaseRepository r) { super(r); } }
