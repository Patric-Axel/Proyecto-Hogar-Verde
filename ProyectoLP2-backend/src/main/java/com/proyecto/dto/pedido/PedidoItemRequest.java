package com.proyecto.dto.pedido;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PedidoItemRequest(@NotNull Integer productoId, @NotNull @Positive Integer cantidad) {
}
