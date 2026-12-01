package com.GPUHUB.GPUHUB.servicio;

import com.GPUHUB.GPUHUB.modelo.Datos;
import com.GPUHUB.GPUHUB.modelo.Almacen;
import com.GPUHUB.GPUHUB.modelo.Producto;
import com.GPUHUB.GPUHUB.repositorio.AlmacenRepositorio;
import com.GPUHUB.GPUHUB.repositorio.CambiosRepositorio;
import com.GPUHUB.GPUHUB.repositorio.DatosRepositorio;
import com.GPUHUB.GPUHUB.repositorio.ProductoRepositorio;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServicioImplTest {

    @Mock
    private ProductoRepositorio productoRepositorio;

    @Mock
    private DatosRepositorio datosRepositorio;

    @Mock
    private AlmacenRepositorio almacenRepositorio;

    @Mock
    private CambiosRepositorio cambiosRepositorio;

    @InjectMocks
    private ProductoServicioImpl productoServicio;

    @Test
    void obtenerProductoPorIdDevuelveProducto() {
        Producto producto = new Producto();
        when(productoRepositorio.findById(2L)).thenReturn(Optional.of(producto));

        assertSame(producto, productoServicio.obtenerProductoPorId(2L));
    }

    @Test
    void eliminarProductoDesvinculaCambiosAntesDeEliminar() {
        productoServicio.eliminarProducto(2L);

        verify(cambiosRepositorio).setProductoNullByProductoId(2L);
        verify(productoRepositorio).deleteById(2L);
    }

    @Test
    void eliminarProductosPorAlmacenNoHaceNadaSiNoExiste() {
        when(almacenRepositorio.findById(5L)).thenReturn(Optional.empty());

        productoServicio.eliminarProductosPorAlmacenId(5L);

        verify(productoRepositorio, never()).deleteById(5L);
    }

    @Test
    void guardarProductoConDatosGuardaSoloDatosConDescripcion() {
        Producto producto = new Producto();
        Producto guardado = new Producto();
        Datos valido = new Datos();
        valido.setDescripcion("Memoria");
        Datos vacio = new Datos();
        vacio.setDescripcion(" ");
        when(productoRepositorio.save(producto)).thenReturn(guardado);

        productoServicio.guardarProductoConDatos(producto, List.of(valido, vacio), null);

        verify(datosRepositorio).save(valido);
        verifyNoMoreInteractions(datosRepositorio);
        assertSame(guardado, valido.getProducto());
        assertEquals(1, valido.getTipo());
    }

    @Test
    void actualizarProductoConDatosUsaAlmacenAsociadoALaTransaccion() {
        Producto producto = new Producto();
        producto.setId_producto(7L);
        producto.setAlmacen(new Almacen());
        Almacen almacenGestionado = new Almacen();
        Producto guardado = new Producto();
        when(almacenRepositorio.getReferenceById(3L)).thenReturn(almacenGestionado);
        when(productoRepositorio.save(producto)).thenReturn(guardado);
        when(datosRepositorio.findByProductoId(7L)).thenReturn(List.of());
        when(productoRepositorio.findByIdConDetalles(7L)).thenReturn(Optional.of(guardado));

        Producto resultado = productoServicio.actualizarProductoConDatos(7L, producto, 3L, null, null);

        assertSame(almacenGestionado, producto.getAlmacen());
        assertSame(guardado, resultado);
        verify(almacenRepositorio).getReferenceById(3L);
    }
}
