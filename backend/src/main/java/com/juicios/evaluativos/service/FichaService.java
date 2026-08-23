package com.juicios.evaluativos.service;
import com.juicios.evaluativos.entity.Ficha;
import com.juicios.evaluativos.repository.FichaRepository;
import org.springframework.stereotype.Service;
@Service public class FichaService extends CrudService<Ficha> { public FichaService(FichaRepository r) { super(r); } }
