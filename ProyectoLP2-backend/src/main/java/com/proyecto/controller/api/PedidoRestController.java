package com.proyecto.controller.api;

import java.net.URI;
import java.security.Principal;
import java.util.List;

import com.proyecto.dto.pedido.PedidoCreateRequest;
import com.proyecto.dto.pedido.PedidoResponse;
import com.proyecto.service.api.PedidoApiService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/pedidos")
public class PedidoRestController {
    private final PedidoApiService service;

    public PedidoRestController(PedidoApiService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<PedidoResponse> crear(Principal principal,
                                                @Valid @RequestBody PedidoCreateRequest request) {
        PedidoResponse creado = service.crear(principal.getName(), request);
        return ResponseEntity.created(URI.create("/api/v1/pedidos/" + creado.id())).body(creado);
    }

    @GetMapping("/mis-pedidos")
    public List<PedidoResponse> propios(Authentication authentication) {
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        return service.segunUsuarioYRol(authentication.getName(), admin);
    }

    @GetMapping
    public List<PedidoResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public PedidoResponse buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }

    @PatchMapping("/{id}/estado")
    public PedidoResponse estado(@PathVariable Integer id, @RequestParam Integer estadoId) {
        return service.cambiarEstado(id, estadoId);
    }
}
