package com.juicios.evaluativos.service;
import com.juicios.evaluativos.entity.Rol;
import com.juicios.evaluativos.repository.RolRepository;
import org.springframework.stereotype.Service;
@Service public class RolService extends CrudService<Rol> { public RolService(RolRepository r) { super(r); } }
