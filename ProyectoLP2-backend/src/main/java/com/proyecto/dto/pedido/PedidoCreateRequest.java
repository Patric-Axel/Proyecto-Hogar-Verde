package com.proyecto.dto.pedido;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

public record PedidoCreateRequest(@NotEmpty List<@Valid PedidoItemRequest> items) {
}
