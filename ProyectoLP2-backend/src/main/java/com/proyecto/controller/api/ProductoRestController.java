package com.proyecto.controller.api;

import java.net.URI;
import java.util.List;

import com.proyecto.dto.producto.ProductoRequest;
import com.proyecto.dto.producto.ProductoResponse;
import com.proyecto.service.api.ProductoApiService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/productos")
public class ProductoRestController {
    private final ProductoApiService service;

    public ProductoRestController(ProductoApiService service) {
        this.service = service;
    }

    //LISTAR TODOS LOS PRODUCTOS
    @GetMapping
    public List<ProductoResponse> listar(@RequestParam(required = false) String nombre,
                                         @RequestParam(required = false) Integer categoriaId) {
        return service.listar(nombre, categoriaId);
    }

    //LISTAR SOLO 6 PRODUCTOS
    @GetMapping("/destacados")
    public List<ProductoResponse> destacados() {
        return service.destacados();
    }

    //BUSCAR POR ID
    @GetMapping("/{id}")
    public ProductoResponse buscar(@PathVariable Integer id) {
        return service.buscar(id);
    }

    //AGREGAR PRODUCTO
    @PostMapping
    public ResponseEntity<ProductoResponse> crear(@Valid @RequestBody ProductoRequest request) {
        ProductoResponse creado = service.crear(request);
        return ResponseEntity.created(URI.create("/api/v1/productos/" + creado.id())).body(creado);
    }

    //ACTUALIZAR PRODUCTO POR ID
    @PutMapping("/{id}")
    public ProductoResponse actualizar(@PathVariable Integer id,
                                       @Valid @RequestBody ProductoRequest request) {
        return service.actualizar(id, request);
    }
}
