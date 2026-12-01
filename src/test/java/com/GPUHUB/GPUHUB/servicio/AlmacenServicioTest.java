package com.GPUHUB.GPUHUB.servicio;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.GPUHUB.GPUHUB.modelo.Almacen;
import com.GPUHUB.GPUHUB.repositorio.AlmacenRepositorio;

@ExtendWith(MockitoExtension.class)
class AlmacenServicioTest {

    @Mock
    private AlmacenRepositorio almacenRepositorio;

    @InjectMocks
    private AlmacenServicio almacenServicio;

    @Test
    void obtenerAlmacenPorIdDevuelveAlmacenEncontrado() {
        Almacen almacen = new Almacen();
        when(almacenRepositorio.findById(7L)).thenReturn(Optional.of(almacen));

        Almacen resultado = almacenServicio.obtenerAlmacenPorId(7L);

        assertSame(almacen, resultado);
    }

    @Test
    void obtenerAlmacenPorIdDevuelveNullCuandoNoExiste() {
        when(almacenRepositorio.findById(7L)).thenReturn(Optional.empty());

        assertNull(almacenServicio.obtenerAlmacenPorId(7L));
    }

    @Test
    void guardarAlmacenUsaRepositorio() {
        Almacen almacen = new Almacen();
        when(almacenRepositorio.save(almacen)).thenReturn(almacen);

        assertSame(almacen, almacenServicio.guardarAlmacen(almacen));
        verify(almacenRepositorio).save(almacen);
    }

    @Test
    void eliminarAlmacenFallaCuandoNoExiste() {
        when(almacenRepositorio.findById(7L)).thenReturn(Optional.empty());

        RuntimeException error = assertThrows(RuntimeException.class,
                () -> almacenServicio.eliminarAlmacen(7L));

        assertEquals("Almacén no encontrado con ID: 7", error.getMessage());
    }

    @Test
    void obtenerAlmacenesPorTiendaDelegaEnRepositorio() {
        List<Almacen> almacenes = List.of(new Almacen());
        when(almacenRepositorio.findByTiendaIdTienda(3L)).thenReturn(almacenes);

        assertSame(almacenes, almacenServicio.obtenerAlmacenesPorTienda(3L));
    }
}
