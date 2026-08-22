package com.proyecto.controller.api;

import java.util.List;

import com.proyecto.dto.catalogo.CatalogoResponse;
import com.proyecto.repository.ICategoriaRepository;
import com.proyecto.repository.IEstadoPedidoRepository;
import com.proyecto.repository.IEstadoRepository;
import com.proyecto.repository.IProveedorRepository;
import com.proyecto.repository.IRolRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/catalogos")
public class CatalogoRestController {
    private final ICategoriaRepository categorias;
    private final IEstadoRepository estados;
    private final IRolRepository roles;
    private final IProveedorRepository proveedores;
    private final IEstadoPedidoRepository estadosPedido;

    public CatalogoRestController(ICategoriaRepository categorias, IEstadoRepository estados,
                                  IRolRepository roles, IProveedorRepository proveedores, IEstadoPedidoRepository estadosPedido) {
        this.categorias = categorias;
        this.estados = estados;
        this.roles = roles;
        this.proveedores = proveedores;
        this.estadosPedido = estadosPedido;
    }

    @GetMapping("/categorias")
    public List<CatalogoResponse> categorias() {
        return categorias.findAll().stream().map(x -> new CatalogoResponse(x.getId_categoria(), x.getNom_categoria())).toList();
    }

    @GetMapping("/estados")
    public List<CatalogoResponse> estados() {
        return estados.findAll().stream().map(x -> new CatalogoResponse(x.getIdestado(), x.getDescripcion())).toList();
    }

    @GetMapping("/roles")
    public List<CatalogoResponse> roles() {
        return roles.findAll().stream().map(x -> new CatalogoResponse(x.getId_rol(), x.getNombre())).toList();
    }

    @GetMapping("/proveedores")
    public List<CatalogoResponse> proveedores() {
        return proveedores.findAll().stream().map(x -> new CatalogoResponse(x.getId_proveedor(), x.getNom_proveedor())).toList();
    }

    @GetMapping("/estados-pedido")
    public List<CatalogoResponse> estadosPedido() {
        return estadosPedido.findAll().stream().map(x -> new CatalogoResponse(x.getIdestado_pedido(), x.getDescripcion())).toList();
    }
}
