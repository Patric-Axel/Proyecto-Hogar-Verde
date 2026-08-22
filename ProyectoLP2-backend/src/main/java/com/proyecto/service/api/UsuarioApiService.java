package com.proyecto.service.api;

import java.time.LocalDateTime;
import java.util.List;

import com.proyecto.dto.auth.RegistroRequest;
import com.proyecto.dto.usuario.UsuarioRequest;
import com.proyecto.dto.usuario.UsuarioResponse;
import com.proyecto.exception.BusinessException;
import com.proyecto.exception.ResourceNotFoundException;
import com.proyecto.mapper.ApiMapper;
import com.proyecto.model.Usuario;
import com.proyecto.repository.IEstadoRepository;
import com.proyecto.repository.IRolRepository;
import com.proyecto.repository.IUsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UsuarioApiService {
    private final IUsuarioRepository usuarios;
    private final IRolRepository roles;
    private final IEstadoRepository estados;
    private final PasswordEncoder encoder;
    private final ApiMapper mapper;

    public UsuarioApiService(IUsuarioRepository usuarios, IRolRepository roles, IEstadoRepository estados,
                             PasswordEncoder encoder, ApiMapper mapper) {
        this.usuarios = usuarios;
        this.roles = roles;
        this.estados = estados;
        this.encoder = encoder;
        this.mapper = mapper;
    }

    public List<UsuarioResponse> listar() {
        return usuarios.findAll().stream().map(mapper::usuario).toList();
    }

    public UsuarioResponse buscar(Integer id) {
        return mapper.usuario(entidad(id));
    }

    public UsuarioResponse buscarCorreo(String correo) {
        Usuario u = usuarios.findByCorreo(correo);
        if (u == null) throw new ResourceNotFoundException("Usuario no encontrado");
        return mapper.usuario(u);
    }

    @Transactional
    public UsuarioResponse registrarCliente(RegistroRequest r) {
        validarCorreo(r.correo(), null);
        Usuario u = new Usuario();
        u.setNombre(r.nombre().trim());
        u.setApellido(r.apellido());
        u.setCorreo(r.correo().trim().toLowerCase());
        u.setContrasena(encoder.encode(r.contrasena()));
        u.setId_rol(2);
        u.setIdestado(1);
        u.setFechaRegistro(LocalDateTime.now());
        return mapper.usuario(usuarios.save(u));
    }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest r) {
        validarCatalogos(r.rolId(), r.estadoId());
        validarCorreo(r.correo(), null);
        if (r.contrasena() == null) throw new BusinessException("La contraseña es obligatoria");
        Usuario u = aplicar(new Usuario(), r);
        u.setFechaRegistro(LocalDateTime.now());
        return mapper.usuario(usuarios.save(u));
    }

    @Transactional
    public UsuarioResponse actualizar(Integer id, UsuarioRequest r) {
        Usuario u = entidad(id);
        validarCatalogos(r.rolId(), r.estadoId());
        validarCorreo(r.correo(), id);
        return mapper.usuario(usuarios.save(aplicar(u, r)));
    }

    private Usuario aplicar(Usuario u, UsuarioRequest r) {
        u.setNombre(r.nombre().trim());
        u.setApellido(r.apellido());
        u.setCorreo(r.correo().trim().toLowerCase());
        u.setId_rol(r.rolId());
        u.setIdestado(r.estadoId());
        if (r.contrasena() != null && !r.contrasena().isBlank()) u.setContrasena(encoder.encode(r.contrasena()));
        return u;
    }

    private void validarCatalogos(Integer rol, Integer estado) {
        if (!roles.existsById(rol)) throw new ResourceNotFoundException("Rol no encontrado");
        if (!estados.existsById(estado)) throw new ResourceNotFoundException("Estado no encontrado");
    }

    private void validarCorreo(String correo, Integer actual) {
        Usuario existente = usuarios.findByCorreo(correo.trim().toLowerCase());
        if (existente != null && !existente.getId_usuario().equals(actual))
            throw new BusinessException("El correo ya está registrado");
    }

    private Usuario entidad(Integer id) {
        return usuarios.findById(id).orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + id));
    }
}
