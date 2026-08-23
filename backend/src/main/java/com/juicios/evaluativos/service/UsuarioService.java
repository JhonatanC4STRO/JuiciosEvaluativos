package com.juicios.evaluativos.service;
import com.juicios.evaluativos.entity.Usuario;
import com.juicios.evaluativos.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
@Service public class UsuarioService extends CrudService<Usuario> { public UsuarioService(UsuarioRepository r) { super(r); } }
