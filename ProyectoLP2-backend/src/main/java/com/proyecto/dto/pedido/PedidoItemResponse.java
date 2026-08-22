package com.proyecto.dto.pedido;

import java.math.BigDecimal;

public record PedidoItemResponse(Integer productoId, String producto, Integer cantidad,
                                 BigDecimal precioUnitario, BigDecimal subtotal) {
}
