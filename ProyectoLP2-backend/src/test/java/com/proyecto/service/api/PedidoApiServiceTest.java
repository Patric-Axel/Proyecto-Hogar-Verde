package com.proyecto.service.api;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import com.proyecto.dto.pedido.PedidoCreateRequest;
import com.proyecto.dto.pedido.PedidoItemRequest;
import com.proyecto.exception.BusinessException;
import com.proyecto.model.Usuario;
import com.proyecto.repository.IDetallePedidoRepository;
import com.proyecto.repository.IEstadoPedidoRepository;
import com.proyecto.repository.IPedidoRepository;
import com.proyecto.repository.IProductoRepository;
import com.proyecto.repository.IUsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PedidoApiServiceTest {
    private IPedidoRepository pedidos;
    private IDetallePedidoRepository detalles;
    private IProductoRepository productos;
    private IUsuarioRepository usuarios;
    private IEstadoPedidoRepository estadosPedido;
    private PedidoApiService service;

    @BeforeEach
    void setUp() {
        pedidos = mock(IPedidoRepository.class);
        detalles = mock(IDetallePedidoRepository.class);
        productos = mock(IProductoRepository.class);
        usuarios = mock(IUsuarioRepository.class);
        estadosPedido = mock(IEstadoPedidoRepository.class);
        service = new PedidoApiService(pedidos, detalles, productos, usuarios, estadosPedido);
        when(usuarios.findByCorreo("cliente@ejemplo.com")).thenReturn(new Usuario());
    }

    @Test
    void rechazaCantidadesAgregadasQueDesbordanEnteroAntesDeConsultarStock() {
        var request = new PedidoCreateRequest(List.of(
                new PedidoItemRequest(7, Integer.MAX_VALUE),
                new PedidoItemRequest(7, 1)));

        assertThrows(BusinessException.class, () -> service.crear("cliente@ejemplo.com", request));

        verify(productos, never()).findByIdForUpdate(7);
        verify(pedidos, never()).save(org.mockito.ArgumentMatchers.any());
    }
}
