package com.juicios.evaluativos.config;

import com.juicios.evaluativos.entity.Rol;
import com.juicios.evaluativos.entity.Usuario;
import com.juicios.evaluativos.repository.RolRepository;
import com.juicios.evaluativos.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminInitializer {
    @Bean
    CommandLineRunner createInitialAdmin(
        UsuarioRepository usuarios,
        RolRepository roles,
        PasswordEncoder passwordEncoder,
        @Value("${app.admin.nombre}") String nombre,
        @Value("${app.admin.email}") String email,
        @Value("${app.admin.password}") String password
    ) {
        return args -> {
            if (usuarios.count() > 0) return;
            Rol adminRole = roles.findByNombre("ADMIN").orElseGet(() -> {
                Rol role = new Rol();
                role.setNombre("ADMIN");
                return roles.save(role);
            });
            Usuario admin = new Usuario();
            admin.setNombre(nombre);
            admin.setEmail(email.toLowerCase());
            admin.setPassword(passwordEncoder.encode(password));
            admin.setRol(adminRole);
            usuarios.save(admin);
        };
    }
}
