package com.proyecto.controller.api;

import java.net.URI;
import java.security.Principal;
import java.util.List;

import com.proyecto.dto.usuario.UsuarioRequest;
import com.proyecto.dto.usuario.UsuarioResponse;
import com.proyecto.service.api.UsuarioApiService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/usuarios")
public class UsuarioRestController {
    private final UsuarioApiService service;

    public UsuarioRestController(UsuarioApiService service) {
        this.service = service;
    }

    @GetMapping
    public List<UsuarioResponse> listar() {
        return service.listar();
    }

    @GetMapping("/me")
    public UsuarioResponse me(Principal principal) {
        return service.buscarCorreo(principal.getName());
    }

    @GetMapping("/{id}")
    public UsuarioResponse buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }

    @PostMapping
    public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody UsuarioRequest request) {
        UsuarioResponse creado = service.crear(request);
        return ResponseEntity.created(URI.create("/api/v1/usuarios/" + creado.id())).body(creado);
    }

    @PutMapping("/{id}")
    public UsuarioResponse actualizar(@PathVariable Integer id,
                                      @Valid @RequestBody UsuarioRequest request) {
        return service.actualizar(id, request);
    }
}
