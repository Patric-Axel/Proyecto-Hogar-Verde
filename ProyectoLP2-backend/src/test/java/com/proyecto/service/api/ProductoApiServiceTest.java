package com.proyecto.service.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import com.proyecto.dto.producto.ProductoRequest;
import com.proyecto.exception.ResourceNotFoundException;
import com.proyecto.mapper.ApiMapper;
import com.proyecto.model.Producto;
import com.proyecto.repository.ICategoriaRepository;
import com.proyecto.repository.IEstadoRepository;
import com.proyecto.repository.IProductoRepository;
import com.proyecto.repository.IProveedorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProductoApiServiceTest {
    private IProductoRepository productos;
    private ICategoriaRepository categorias;
    private IProveedorRepository proveedores;
    private IEstadoRepository estados;
    private ProductoApiService service;

    @BeforeEach
    void setUp() {
        productos = mock(IProductoRepository.class);
        categorias = mock(ICategoriaRepository.class);
        proveedores = mock(IProveedorRepository.class);
        estados = mock(IEstadoRepository.class);
        service = new ProductoApiService(productos, categorias, proveedores, estados, new ApiMapper());
    }

    @Test
    void dadoUnProductoExistenteCuandoSeBuscaEntoncesSeDevuelveMapeado() {
        Producto producto = new Producto();
        producto.setId_producto(4);
        producto.setNombre("Aloe");
        when(productos.findById(4)).thenReturn(Optional.of(producto));

        var resultado = service.buscar(4);

        assertEquals(4, resultado.id());
        assertEquals("Aloe", resultado.nombre());
    }

    @Test
    void dadoUnIdInexistenteCuandoSeBuscaEntoncesSeInformaNoEncontrado() {
        when(productos.findById(88)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.buscar(88));
    }

    @Test
    void dadoCatalogosValidosCuandoSeCreaEntoncesSeLimpiaYGuardaElProducto() {
        var request = new ProductoRequest("  Helecho ", "  Interior ", new BigDecimal("12.50"), 3, 1, 2, 5, null);
        when(categorias.existsById(2)).thenReturn(true);
        when(proveedores.existsById(5)).thenReturn(true);
        when(estados.existsById(1)).thenReturn(true);
        when(productos.save(any(Producto.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var resultado = service.crear(request);

        assertEquals("Helecho", resultado.nombre());
        assertEquals("Interior", resultado.descripcion());
        assertEquals(new BigDecimal("12.50"), resultado.precio());
        verify(productos).save(any(Producto.class));
    }

    @Test
    void dadaUnaCategoriaInexistenteCuandoSeCreaEntoncesFallaSinGuardar() {
        var request = new ProductoRequest("Helecho", "Interior", BigDecimal.TEN, 3, 1, 2, 5, null);
        when(categorias.existsById(2)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> service.crear(request));

        verify(productos, never()).save(any(Producto.class));
        verify(proveedores, never()).existsById(any());
    }

    @Test
    void dadosFiltrosCuandoSeListaEntoncesSeDevuelvenLosProductosMapeados() {
        Producto producto = new Producto();
        producto.setId_producto(1);
        producto.setNombre("Cactus");
        when(productos.findAll(any(org.springframework.data.jpa.domain.Specification.class)))
                .thenReturn(List.of(producto));

        var resultado = service.listar("cactus", 3);

        assertEquals(1, resultado.size());
        assertEquals("Cactus", resultado.getFirst().nombre());
    }
}
