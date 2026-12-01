package com.GPUHUB.GPUHUB.servicio;

import com.GPUHUB.GPUHUB.modelo.Cambios;
import com.GPUHUB.GPUHUB.modelo.Producto;
import com.GPUHUB.GPUHUB.modelo.Trabajador;
import com.GPUHUB.GPUHUB.repositorio.CambiosRepositorio;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CambiosServicioImplTest {

    @Mock
    private CambiosRepositorio cambiosRepositorio;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private CambiosServicioImpl cambiosServicio;

    @Test
    void guardarCambioValidaYGuardaLaEntidad() {
        Cambios cambio = new Cambios();
        when(cambiosRepositorio.save(cambio)).thenReturn(cambio);

        assertSame(cambio, cambiosServicio.guardarCambio(cambio));
    }

    @Test
    @SuppressWarnings("null")
    void registrarCreacionSerializaYGuardaElCambio() throws Exception {
        Producto producto = new Producto();
        producto.setMarcaEnsambladora("Marca");
        producto.setModelo("Modelo");
        Trabajador trabajador = new Trabajador();
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");

        cambiosServicio.registrarCreacionProducto(producto, trabajador);

        verify(cambiosRepositorio).save(org.mockito.ArgumentMatchers.notNull(Cambios.class));
    }

    @Test
    void registrarCreacionNoGuardaSiFallaLaSerializacion() throws Exception {
        Producto producto = new Producto();
        producto.setMarcaEnsambladora("Marca");
        producto.setModelo("Modelo");
        when(objectMapper.writeValueAsString(any()))
                .thenThrow(new com.fasterxml.jackson.core.JsonProcessingException("error") { });

        cambiosServicio.registrarCreacionProducto(producto, new Trabajador());

        verifyNoInteractions(cambiosRepositorio);
    }
}
