package com.proyecto.controller.api;

import java.security.Principal;

import com.proyecto.dto.auth.LoginRequest;
import com.proyecto.dto.auth.RegistroRequest;
import com.proyecto.dto.usuario.UsuarioResponse;
import com.proyecto.service.api.UsuarioApiService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthRestController {
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository contextRepository;
    private final UsuarioApiService usuarios;

    public AuthRestController(AuthenticationManager authenticationManager, SecurityContextRepository contextRepository,
                              UsuarioApiService usuarios) {
        this.authenticationManager = authenticationManager;
        this.contextRepository = contextRepository;
        this.usuarios = usuarios;
    }

    @PostMapping("/login")
    public UsuarioResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest servletRequest,
                                 HttpServletResponse servletResponse) {
        var authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.correo(), request.contrasena()));
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        contextRepository.saveContext(context, servletRequest, servletResponse);
        return usuarios.buscarCorreo(authentication.getName());
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse register(@Valid @RequestBody RegistroRequest request) {
        return usuarios.registrarCliente(request);
    }

    @GetMapping("/me")
    public UsuarioResponse me(Principal principal) {
        return usuarios.buscarCorreo(principal.getName());
    }
}
