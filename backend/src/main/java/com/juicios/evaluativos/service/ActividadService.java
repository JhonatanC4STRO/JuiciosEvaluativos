package com.juicios.evaluativos.service;
import com.juicios.evaluativos.entity.Actividad;
import com.juicios.evaluativos.repository.ActividadRepository;
import org.springframework.stereotype.Service;
@Service public class ActividadService extends CrudService<Actividad> { public ActividadService(ActividadRepository r) { super(r); } }
