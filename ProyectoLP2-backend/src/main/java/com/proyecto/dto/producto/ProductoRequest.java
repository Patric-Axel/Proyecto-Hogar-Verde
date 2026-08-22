package com.proyecto.dto.producto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ProductoRequest(
        @NotBlank @Size(max = 100) String nombre,
        @NotBlank @Size(max = 100) String descripcion,
        @NotNull @Positive BigDecimal precio,
        @NotNull @PositiveOrZero Integer cantidad,
        @NotNull Integer estadoId,
        @NotNull Integer categoriaId,
        @NotNull Integer proveedorId,
        @Size(max = 255) String imagen) {
}
