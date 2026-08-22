package com.proyecto.service.api;

import java.util.List;

import com.proyecto.dto.producto.ProductoRequest;
import com.proyecto.dto.producto.ProductoResponse;
import com.proyecto.exception.ResourceNotFoundException;
import com.proyecto.mapper.ApiMapper;
import com.proyecto.model.Producto;
import com.proyecto.repository.ICategoriaRepository;
import com.proyecto.repository.IEstadoRepository;
import com.proyecto.repository.IProductoRepository;
import com.proyecto.repository.IProveedorRepository;
import com.proyecto.repository.specification.ProductoSpecification;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProductoApiService {
    private final IProductoRepository productos;
    private final ICategoriaRepository categorias;
    private final IProveedorRepository proveedores;
    private final IEstadoRepository estados;
    private final ApiMapper mapper;

    public ProductoApiService(IProductoRepository productos, ICategoriaRepository categorias,
                              IProveedorRepository proveedores, IEstadoRepository estados, ApiMapper mapper) {
        this.productos = productos;
        this.categorias = categorias;
        this.proveedores = proveedores;
        this.estados = estados;
        this.mapper = mapper;
    }

    public List<ProductoResponse> listar(String nombre, Integer categoriaId) {
        Specification<Producto> spec = Specification.where(ProductoSpecification.nombreContiene(nombre))
                .and(ProductoSpecification.porCategoria(categoriaId));
        return productos.findAll(spec).stream().map(mapper::producto).toList();
    }

    public List<ProductoResponse> destacados() {
        return productos.listarTop6().stream().map(mapper::producto).toList();
    }

    public ProductoResponse buscar(Integer id) {
        return mapper.producto(entidad(id));
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest request) {
        return mapper.producto(productos.save(aplicar(new Producto(), request)));
    }

    @Transactional
    public ProductoResponse actualizar(Integer id, ProductoRequest request) {
        return mapper.producto(productos.save(aplicar(entidad(id), request)));
    }

    private Producto aplicar(Producto p, ProductoRequest r) {
        if (!categorias.existsById(r.categoriaId())) throw new ResourceNotFoundException("Categoría no encontrada");
        if (!proveedores.existsById(r.proveedorId())) throw new ResourceNotFoundException("Proveedor no encontrado");
        if (!estados.existsById(r.estadoId())) throw new ResourceNotFoundException("Estado no encontrado");
        p.setNombre(r.nombre().trim());
        p.setDescripcion(r.descripcion().trim());
        p.setPrecio(r.precio());
        p.setCantidad(r.cantidad());
        p.setIdestado(r.estadoId());
        p.setId_categoria(r.categoriaId());
        p.setId_proveedor(r.proveedorId());
        p.setImagen(r.imagen());
        return p;
    }

    private Producto entidad(Integer id) {
        return productos.findById(id).orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + id));
    }
}
