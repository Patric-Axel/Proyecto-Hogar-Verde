package com.proyecto.service.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import com.proyecto.dto.auth.RegistroRequest;
import com.proyecto.dto.usuario.UsuarioRequest;
import com.proyecto.exception.BusinessException;
import com.proyecto.exception.ResourceNotFoundException;
import com.proyecto.mapper.ApiMapper;
import com.proyecto.model.Usuario;
import com.proyecto.repository.IEstadoRepository;
import com.proyecto.repository.IRolRepository;
import com.proyecto.repository.IUsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

class UsuarioApiServiceTest {
    private IUsuarioRepository usuarios;
    private IRolRepository roles;
    private IEstadoRepository estados;
    private PasswordEncoder encoder;
    private UsuarioApiService service;

    @BeforeEach
    void setUp() {
        usuarios = mock(IUsuarioRepository.class);
        roles = mock(IRolRepository.class);
        estados = mock(IEstadoRepository.class);
        encoder = mock(PasswordEncoder.class);
        service = new UsuarioApiService(usuarios, roles, estados, encoder, new ApiMapper());
    }

    @Test
    void dadaUnaSolicitudValidaCuandoSeRegistraEntoncesSeNormalizaCorreoYSeCodificaClave() {
        var request = new RegistroRequest(" Ana ", "Lopez", " ANA@EXAMPLE.COM ", "clave-segura");
        when(usuarios.findByCorreo("ana@example.com")).thenReturn(null);
        when(encoder.encode("clave-segura")).thenReturn("hash");
        when(usuarios.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var resultado = service.registrarCliente(request);

        assertEquals("Ana", resultado.nombre());
        assertEquals("ana@example.com", resultado.correo());
        verify(encoder).encode("clave-segura");
        verify(usuarios).save(any(Usuario.class));
    }

    @Test
    void dadoUnCorreoRegistradoCuandoSeRegistraEntoncesFallaSinGuardar() {
        var request = new RegistroRequest("Ana", null, "ana@example.com", "clave-segura");
        Usuario existente = new Usuario();
        existente.setId_usuario(9);
        when(usuarios.findByCorreo("ana@example.com")).thenReturn(existente);

        assertThrows(BusinessException.class, () -> service.registrarCliente(request));

        verify(usuarios, never()).save(any(Usuario.class));
        verify(encoder, never()).encode(any(CharSequence.class));
    }

    @Test
    void dadosCatalogosValidosCuandoSeCreaUsuarioEntoncesSeNormalizanDatosYSeCodificaClave() {
        var request = new UsuarioRequest(" Luis ", "Perez", " LUIS@EXAMPLE.COM ", "clave-segura", 2, 1);
        when(roles.existsById(2)).thenReturn(true);
        when(estados.existsById(1)).thenReturn(true);
        when(usuarios.findByCorreo("luis@example.com")).thenReturn(null);
        when(encoder.encode("clave-segura")).thenReturn("hash");
        when(usuarios.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var resultado = service.crear(request);

        assertEquals("Luis", resultado.nombre());
        assertEquals("luis@example.com", resultado.correo());
        verify(encoder).encode("clave-segura");
    }

    @Test
    void dadoUnRolInexistenteCuandoSeCreaUsuarioEntoncesFallaSinGuardar() {
        var request = new UsuarioRequest("Luis", null, "luis@example.com", "clave-segura", 8, 1);
        when(roles.existsById(8)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> service.crear(request));

        verify(usuarios, never()).save(any(Usuario.class));
        verify(estados, never()).existsById(any());
    }

    @Test
    void dadoUnUsuarioExistenteCuandoSeActualizaSinClaveEntoncesSeConservaLaClave() {
        Usuario existente = new Usuario();
        existente.setId_usuario(6);
        existente.setContrasena("hash-anterior");
        when(usuarios.findById(6)).thenReturn(Optional.of(existente));
        when(roles.existsById(2)).thenReturn(true);
        when(estados.existsById(1)).thenReturn(true);
        when(usuarios.findByCorreo("luis@example.com")).thenReturn(null);
        when(usuarios.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var resultado = service.actualizar(6,
                new UsuarioRequest("Luis", null, "luis@example.com", null, 2, 1));

        assertEquals("hash-anterior", existente.getContrasena());
        assertEquals("luis@example.com", resultado.correo());
        verify(encoder, never()).encode(any(CharSequence.class));
    }

    @Test
    void dadoUnCorreoInexistenteCuandoSeBuscaEntoncesSeInformaNoEncontrado() {
        when(usuarios.findByCorreo("nadie@example.com")).thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () -> service.buscarCorreo("nadie@example.com"));
    }
}
