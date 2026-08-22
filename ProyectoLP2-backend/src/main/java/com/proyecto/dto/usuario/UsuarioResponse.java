package com.proyecto.dto.usuario;

import java.time.LocalDateTime;

public record UsuarioResponse(
        Integer id,
        String nombre,
        String apellido,
        String correo,
        Integer rolId,
        String rol,
        Integer estadoId,
        String estado,
        LocalDateTime fechaRegistro
) {
}
