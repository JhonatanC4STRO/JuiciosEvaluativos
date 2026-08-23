package com.juicios.evaluativos.controller;

import com.juicios.evaluativos.entity.Usuario;
import com.juicios.evaluativos.repository.UsuarioRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarios;

    public AuthController(AuthenticationConfiguration configuration, UsuarioRepository usuarios) throws Exception {
        this.authenticationManager = configuration.getAuthenticationManager();
        this.usuarios = usuarios;
    }

    @PostMapping("/login")
    public AuthUser login(@Valid @RequestBody LoginRequest request, HttpServletRequest servletRequest) {
        Authentication authentication = authenticationManager.authenticate(
            UsernamePasswordAuthenticationToken.unauthenticated(request.email(), request.password()));
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        HttpSession session = servletRequest.getSession(true);
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);
        return currentUser(authentication);
    }

    @GetMapping("/me")
    public AuthUser me(Authentication authentication) {
        return currentUser(authentication);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
        SecurityContextHolder.clearContext();
    }

    private AuthUser currentUser(Authentication authentication) {
        Usuario usuario = usuarios.findByEmailIgnoreCase(authentication.getName()).orElseThrow();
        return new AuthUser(usuario.getId(), usuario.getNombre(), usuario.getEmail(), usuario.getRol().getNombre());
    }

    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}
    public record AuthUser(Long id, String nombre, String email, String rol) {}
}
