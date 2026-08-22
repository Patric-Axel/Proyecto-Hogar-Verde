package com.proyecto.mapper;

import com.proyecto.dto.producto.ProductoResponse;
import com.proyecto.dto.usuario.UsuarioResponse;
import com.proyecto.model.Producto;
import com.proyecto.model.Usuario;
import org.springframework.stereotype.Component;

@Component
public class ApiMapper {
    public ProductoResponse producto(Producto p) {
        return new ProductoResponse(p.getId_producto(), p.getNombre(), p.getDescripcion(), p.getPrecio(),
                p.getCantidad(), p.getIdestado(),
                p.getObjEstadoProducto() == null ? null : p.getObjEstadoProducto().getDescripcion(),
                p.getId_categoria(), p.getObjCategoria() == null ? null : p.getObjCategoria().getNom_categoria(),
                p.getId_proveedor(), p.getObjProveedor() == null ? null : p.getObjProveedor().getNom_proveedor(),
                p.getImagen());
    }

    public UsuarioResponse usuario(Usuario u) {
        return new UsuarioResponse(u.getId_usuario(), u.getNombre(), u.getApellido(), u.getCorreo(),
                u.getId_rol(), u.getObjRol() == null ? null : u.getObjRol().getNombre(),
                u.getIdestado(), u.getObjEstado() == null ? null : u.getObjEstado().getDescripcion(),
                u.getFechaRegistro());
    }
}
