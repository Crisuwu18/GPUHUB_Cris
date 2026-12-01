package com.GPUHUB.GPUHUB.servicio;

import com.GPUHUB.GPUHUB.dto.RegistroUsuarioDTO;
import com.GPUHUB.GPUHUB.modelo.Tienda;
import com.GPUHUB.GPUHUB.modelo.Usuario;
import com.GPUHUB.GPUHUB.repositorio.TiendaRepositorio;
import com.GPUHUB.GPUHUB.repositorio.UsuarioRepositorio;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServicioImplTest {

    @Mock
    private UsuarioRepositorio usuarioRepositorio;

    @Mock
    private TiendaRepositorio tiendaRepositorio;

    @Mock
    private PasswordEncoder passwordEncoder;

    private UsuarioServicioImpl usuarioServicio() {
        return new UsuarioServicioImpl(usuarioRepositorio, tiendaRepositorio, passwordEncoder);
    }

    @Test
    void buscarPorCorreoDevuelveUsuario() {
        Usuario usuario = new Usuario();
        when(usuarioRepositorio.findByCorreo("user@example.com")).thenReturn(Optional.of(usuario));

        assertSame(usuario, usuarioServicio().buscarPorCorreo("user@example.com"));
    }

    @Test
    void buscarPorCorreoFallaCuandoNoExiste() {
        when(usuarioRepositorio.findByCorreo("missing@example.com")).thenReturn(Optional.empty());

        UsernameNotFoundException error = assertThrows(UsernameNotFoundException.class,
                () -> usuarioServicio().buscarPorCorreo("missing@example.com"));
        assertTrue(error.getMessage().contains("Usuario no encontrado"));
    }

    @Test
    void guardarRechazaCorreoDuplicado() {
        RegistroUsuarioDTO registro = new RegistroUsuarioDTO();
        registro.setCorreo("user@example.com");
        when(usuarioRepositorio.existsByCorreo("user@example.com")).thenReturn(true);

        RuntimeException error = assertThrows(RuntimeException.class,
                () -> usuarioServicio().guardar(registro));
        assertTrue(error.getMessage().contains("correo"));
        }

        @Test
        void guardarCodificaLaContrasenaCuandoNoHayDuplicados() {
        RegistroUsuarioDTO registro = new RegistroUsuarioDTO();
        registro.setCorreo("user@example.com");
        registro.setContrasena("secret");
        when(passwordEncoder.encode("secret")).thenReturn("encoded-secret");

        usuarioServicio().guardar(registro);

        verify(passwordEncoder).encode("secret");
    }

    @Test
    void obtenerTiendaDeUsuarioDevuelveTienda() {
        Tienda tienda = new Tienda();
        Usuario usuario = new Usuario();
        usuario.setTienda(tienda);
        when(usuarioRepositorio.findById(9L)).thenReturn(Optional.of(usuario));

        assertSame(tienda, usuarioServicio().obtenerTiendaDeUsuario(9L));
    }
}
