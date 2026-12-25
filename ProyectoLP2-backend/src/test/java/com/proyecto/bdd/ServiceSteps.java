package com.proyecto.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import com.proyecto.dto.auth.RegistroRequest;
import com.proyecto.dto.producto.ProductoRequest;
import com.proyecto.exception.BusinessException;
import com.proyecto.exception.ResourceNotFoundException;
import com.proyecto.mapper.ApiMapper;
import com.proyecto.model.Producto;
import com.proyecto.model.Usuario;
import com.proyecto.repository.ICategoriaRepository;
import com.proyecto.repository.IEstadoRepository;
import com.proyecto.repository.IProductoRepository;
import com.proyecto.repository.IProveedorRepository;
import com.proyecto.repository.IRolRepository;
import com.proyecto.repository.IUsuarioRepository;
import com.proyecto.service.api.ProductoApiService;
import com.proyecto.service.api.UsuarioApiService;
import io.cucumber.java.Before;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Entonces;
import io.cucumber.java.es.Y;
import org.springframework.security.crypto.password.PasswordEncoder;

public class ServiceSteps {
    private IProductoRepository productos;
    private ICategoriaRepository categorias;
    private IProveedorRepository proveedores;
    private IEstadoRepository estados;
    private IUsuarioRepository usuarios;
    private PasswordEncoder encoder;
    private ProductoApiService productoService;
    private UsuarioApiService usuarioService;
    private ProductoRequest productoRequest;
    private RegistroRequest registroRequest;
    private Exception error;
    private Object resultado;

    @Before
    public void preparar() {
        productos = mock(IProductoRepository.class);
        categorias = mock(ICategoriaRepository.class);
        proveedores = mock(IProveedorRepository.class);
        estados = mock(IEstadoRepository.class);
        usuarios = mock(IUsuarioRepository.class);
        encoder = mock(PasswordEncoder.class);
        productoService = new ProductoApiService(productos, categorias, proveedores, estados, new ApiMapper());
        usuarioService = new UsuarioApiService(usuarios, mock(IRolRepository.class), estados, encoder, new ApiMapper());
        error = null;
        resultado = null;
    }

    @Dado("que la categoría, proveedor y estado existen")
    public void catalogosValidos() {
        when(categorias.existsById(2)).thenReturn(true);
        when(proveedores.existsById(5)).thenReturn(true);
        when(estados.existsById(1)).thenReturn(true);
    }

    @Cuando("el administrador crea un producto con espacios alrededor de sus textos")
    public void crearProducto() {
        productoRequest = new ProductoRequest(" Helecho ", " Interior ", BigDecimal.TEN, 3, 1, 2, 5, null);
        when(productos.save(any(Producto.class))).thenAnswer(call -> call.getArgument(0));
        resultado = productoService.crear(productoRequest);
    }

    @Entonces("se guarda con los textos normalizados")
    public void productoNormalizado() {
        var response = (com.proyecto.dto.producto.ProductoResponse) resultado;
        assertEquals("Helecho", response.nombre());
        assertEquals("Interior", response.descripcion());
        verify(productos).save(any(Producto.class));
    }

    @Dado("que la categoría indicada no existe")
    public void categoriaInexistente() {
        when(categorias.existsById(2)).thenReturn(false);
        productoRequest = new ProductoRequest("Helecho", "Interior", BigDecimal.TEN, 3, 1, 2, 5, null);
    }

    @Cuando("el administrador intenta crear el producto")
    public void intentarCrearProducto() {
        try { productoService.crear(productoRequest); } catch (Exception ex) { error = ex; }
    }

    @Entonces("se informa que la categoría no fue encontrada")
    public void errorCategoria() {
        assertEquals(ResourceNotFoundException.class, error.getClass());
    }

    @Y("el producto no se guarda")
    public void productoNoGuardado() { verify(productos, never()).save(any(Producto.class)); }

    @Dado("que el correo no está registrado")
    public void correoNuevo() {
        when(usuarios.findByCorreo("ana@example.com")).thenReturn(null);
        when(encoder.encode("clave-segura")).thenReturn("encoded-password");
        when(usuarios.save(any(Usuario.class))).thenAnswer(call -> call.getArgument(0));
        registroRequest = new RegistroRequest("Ana", null, " ANA@EXAMPLE.COM ", "clave-segura");
    }

    @Cuando("se registra un cliente con correo en mayúsculas y espacios")
    public void registrarCliente() { resultado = usuarioService.registrarCliente(registroRequest); }

    @Entonces("el correo queda normalizado y la contraseña codificada")
    public void datosUsuarioNormalizados() {
        var response = (com.proyecto.dto.usuario.UsuarioResponse) resultado;
        assertEquals("ana@example.com", response.correo());
        verify(encoder).encode("clave-segura");
    }

    @Dado("que el correo ya pertenece a un usuario")
    public void correoExistente() {
        Usuario existente = new Usuario();
        existente.setId_usuario(5);
        when(usuarios.findByCorreo("ana@example.com")).thenReturn(existente);
        registroRequest = new RegistroRequest("Ana", null, "ana@example.com", "clave-segura");
    }

    @Cuando("se intenta registrar un cliente con ese correo")
    public void intentarRegistroDuplicado() {
        try { usuarioService.registrarCliente(registroRequest); } catch (Exception ex) { error = ex; }
    }

    @Entonces("se informa que el correo ya está registrado")
    public void errorCorreoExistente() { assertEquals(BusinessException.class, error.getClass()); }

    @Y("no se guarda otro usuario")
    public void usuarioNoGuardado() { verify(usuarios, never()).save(any(Usuario.class)); }
}
