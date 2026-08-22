package com.proyecto.dto.pedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(Integer id, LocalDateTime fecha, Integer usuarioId, String usuario,
                             String usuarioApellido, String usuarioCorreo,
                             Integer estadoId, String estado, BigDecimal total, List<PedidoItemResponse> items) {
}
