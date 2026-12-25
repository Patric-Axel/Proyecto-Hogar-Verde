package com.proyecto.service.api;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.proyecto.dto.pedido.PedidoCreateRequest;
import com.proyecto.dto.pedido.PedidoItemResponse;
import com.proyecto.dto.pedido.PedidoResponse;
import com.proyecto.exception.BusinessException;
import com.proyecto.exception.ResourceNotFoundException;
import com.proyecto.model.DetallePedido;
import com.proyecto.model.Pedido;
import com.proyecto.model.Producto;
import com.proyecto.model.Usuario;
import com.proyecto.repository.IDetallePedidoRepository;
import com.proyecto.repository.IEstadoPedidoRepository;
import com.proyecto.repository.IPedidoRepository;
import com.proyecto.repository.IProductoRepository;
import com.proyecto.repository.IUsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class PedidoApiService {
    private final IPedidoRepository pedidos;
    private final IDetallePedidoRepository detalles;
    private final IProductoRepository productos;
    private final IUsuarioRepository usuarios;
    private final IEstadoPedidoRepository estadosPedido;

    public PedidoApiService(IPedidoRepository pedidos, IDetallePedidoRepository detalles,
                            IProductoRepository productos, IUsuarioRepository usuarios, IEstadoPedidoRepository estadosPedido) {
        this.pedidos = pedidos;
        this.detalles = detalles;
        this.productos = productos;
        this.usuarios = usuarios;
        this.estadosPedido = estadosPedido;
    }

    @Transactional
    public PedidoResponse crear(String correo, PedidoCreateRequest request) {
        Usuario usuario = usuario(correo);
        Map<Integer, Integer> cantidades = new LinkedHashMap<>();
        request.items().forEach(item -> {
            try {
                cantidades.merge(item.productoId(), item.cantidad(), Math::addExact);
            } catch (ArithmeticException ex) {
                throw new BusinessException("La cantidad solicitada supera el máximo permitido para un producto.");
            }
        });

        Map<Integer, Producto> productosPedido = new LinkedHashMap<>();
        cantidades.keySet().stream().sorted().forEach(productoId -> {
            Producto producto = productos.findByIdForUpdate(productoId)
                    .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + productoId));
            if (!Integer.valueOf(1).equals(producto.getIdestado())) {
                throw new BusinessException("El producto no está activo: " + producto.getNombre());
            }
            int solicitada = cantidades.get(productoId);
            if (producto.getCantidad() < solicitada) {
                throw new BusinessException("Stock insuficiente para " + producto.getNombre()
                        + ". Disponible: " + producto.getCantidad() + ", solicitado: " + solicitada + ".");
            }
            productosPedido.put(productoId, producto);
        });

        Pedido pedido = new Pedido();
        pedido.setFec_pedido(LocalDateTime.now());
        pedido.setId_usuario(usuario.getId_usuario());
        pedido.setIdestado_pedido(1);
        pedido.setTotal(BigDecimal.ZERO);
        pedido = pedidos.save(pedido);

        BigDecimal total = BigDecimal.ZERO;
        for (var entry : cantidades.entrySet()) {
            Producto producto = productosPedido.get(entry.getKey());
            int cantidad = entry.getValue();
            BigDecimal subtotal = producto.getPrecio().multiply(BigDecimal.valueOf(cantidad));
            DetallePedido detalle = new DetallePedido();
            detalle.setId_pedido(pedido.getId_pedido());
            detalle.setId_producto(producto.getId_producto());
            detalle.setCantidad(cantidad);
            detalle.setPrecio_unitario(producto.getPrecio());
            detalle.setSubtotal(subtotal);
            detalles.save(detalle);
            producto.setCantidad(producto.getCantidad() - cantidad);
            productos.save(producto);
            total = total.add(subtotal);
        }
        pedido.setTotal(total);
        pedidos.save(pedido);
        return respuesta(pedido);
    }

    public List<PedidoResponse> propios(String correo) {
        return pedidos.findByUsuarioId(usuario(correo).getId_usuario()).stream().map(this::respuesta).toList();
    }

    public List<PedidoResponse> segunUsuarioYRol(String correo, boolean admin) {
        return admin ? listar() : propios(correo);
    }

    public List<PedidoResponse> listar() {
        return pedidos.findAll().stream().map(this::respuesta).toList();
    }

    public PedidoResponse buscar(Integer id) {
        return respuesta(pedidos.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado: " + id)));
    }

    @Transactional
    public PedidoResponse cambiarEstado(Integer id, Integer estadoId) {
        if (!estadosPedido.existsById(estadoId)) {
            throw new ResourceNotFoundException("Estado de pedido no encontrado");
        }
        Pedido pedido = pedidos.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado: " + id));
        pedido.setIdestado_pedido(estadoId);
        return respuesta(pedidos.save(pedido));
    }

    private PedidoResponse respuesta(Pedido pedido) {
        List<PedidoItemResponse> items = detalles.findByPedidoId(pedido.getId_pedido()).stream()
                .map(detalle -> new PedidoItemResponse(detalle.getId_producto(),
                        detalle.getObjProductopedido() == null ? null : detalle.getObjProductopedido().getNombre(),
                        detalle.getCantidad(), detalle.getPrecio_unitario(), detalle.getSubtotal()))
                .toList();
        Usuario cliente = pedido.getObjUsuario() != null ? pedido.getObjUsuario()
                : usuarios.findById(pedido.getId_usuario()).orElse(null);
        return new PedidoResponse(pedido.getId_pedido(), pedido.getFec_pedido(), pedido.getId_usuario(),
                cliente == null ? null : cliente.getNombre(),
                cliente == null ? null : cliente.getApellido(),
                cliente == null ? null : cliente.getCorreo(),
                pedido.getIdestado_pedido(),
                pedido.getObjEstado_pedido() == null ? null : pedido.getObjEstado_pedido().getDescripcion(),
                pedido.getTotal(), items);
    }

    private Usuario usuario(String correo) {
        Usuario usuario = usuarios.findByCorreo(correo);
        if (usuario == null) {
            throw new ResourceNotFoundException("Usuario autenticado no encontrado");
        }
        return usuario;
    }
}
