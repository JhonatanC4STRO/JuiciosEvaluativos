package com.juicios.evaluativos.service;
import com.juicios.evaluativos.entity.Programa;
import com.juicios.evaluativos.repository.ProgramaRepository;
import org.springframework.stereotype.Service;
@Service public class ProgramaService extends CrudService<Programa> { public ProgramaService(ProgramaRepository r) { super(r); } }
