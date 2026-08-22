package com.proyecto.dto.producto;

import java.math.BigDecimal;

public record ProductoResponse(Integer id, String nombre, String descripcion, BigDecimal precio,
                               Integer cantidad, Integer estadoId, String estado, Integer categoriaId, String categoria,
                               Integer proveedorId, String proveedor, String imagen) {
}
