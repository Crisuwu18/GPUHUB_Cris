package com.GPUHUB.GPUHUB.servicio;

import com.GPUHUB.GPUHUB.modelo.Tienda;
import com.GPUHUB.GPUHUB.repositorio.TiendaRepositorio;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TiendaServicioImplTest {

    @Mock
    private TiendaRepositorio tiendaRepositorio;

    @InjectMocks
    private TiendaServicioImpl tiendaServicio;

    @Test
    void guardarTiendaRechazaRucDuplicado() {
        Tienda tienda = new Tienda();
        tienda.setRuc("123");
        when(tiendaRepositorio.existsByRuc("123")).thenReturn(true);

        RuntimeException error = assertThrows(RuntimeException.class,
                () -> tiendaServicio.guardarTienda(tienda));

        assertTrue(error.getMessage().contains("RUC"));
        verify(tiendaRepositorio, never()).save(tienda);
    }

    @Test
    void guardarTiendaGuardaCuandoNoHayDuplicados() {
        Tienda tienda = new Tienda();
        tienda.setRuc("123");
        tienda.setNombreTienda("GPU Store");
        when(tiendaRepositorio.save(tienda)).thenReturn(tienda);

        assertSame(tienda, tiendaServicio.guardarTienda(tienda));
        verify(tiendaRepositorio).save(tienda);
    }

    @Test
    void eliminarTiendaRechazaTiendaConUsuarios() {
        Tienda tienda = new Tienda();
        tienda.setUsuarios(new HashSet<>(java.util.Set.of(new com.GPUHUB.GPUHUB.modelo.Usuario())));
        when(tiendaRepositorio.findById(4L)).thenReturn(Optional.of(tienda));

        RuntimeException error = assertThrows(RuntimeException.class,
                () -> tiendaServicio.eliminarTienda(4L));

        assertTrue(error.getMessage().contains("usuarios asociados"));
        verify(tiendaRepositorio, never()).delete(tienda);
    }

    @Test
    void obtenerTiendaPorIdFallaCuandoNoExiste() {
        when(tiendaRepositorio.findById(4L)).thenReturn(Optional.empty());

        RuntimeException error = assertThrows(RuntimeException.class,
            () -> tiendaServicio.obtenerTiendaPorId(4L));
        assertTrue(error.getMessage().contains("Tienda no encontrada"));
    }
}
