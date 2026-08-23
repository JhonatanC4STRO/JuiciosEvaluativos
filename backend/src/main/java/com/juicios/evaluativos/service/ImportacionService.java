package com.juicios.evaluativos.service;
import com.juicios.evaluativos.entity.Importacion;
import com.juicios.evaluativos.repository.ImportacionRepository;
import org.springframework.stereotype.Service;
@Service public class ImportacionService extends CrudService<Importacion> { public ImportacionService(ImportacionRepository r) { super(r); } }
