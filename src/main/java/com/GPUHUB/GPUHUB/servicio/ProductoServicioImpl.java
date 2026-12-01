package com.GPUHUB.GPUHUB.servicio;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.GPUHUB.GPUHUB.modelo.Almacen;
import com.GPUHUB.GPUHUB.modelo.Datos;
import com.GPUHUB.GPUHUB.modelo.Producto;
import com.GPUHUB.GPUHUB.repositorio.AlmacenRepositorio;
import com.GPUHUB.GPUHUB.repositorio.CambiosRepositorio;
import com.GPUHUB.GPUHUB.repositorio.DatosRepositorio;
import com.GPUHUB.GPUHUB.repositorio.ProductoRepositorio;

@Service
public class ProductoServicioImpl implements ProductoServicio {

    private final ProductoRepositorio productoRepositorio;
    private final DatosRepositorio datosRepositorio;
    private final AlmacenRepositorio almacenRepositorio;
    private final CambiosRepositorio cambiosRepositorio;

    public ProductoServicioImpl(ProductoRepositorio productoRepositorio,
                                DatosRepositorio datosRepositorio,
                                AlmacenRepositorio almacenRepositorio,
                                CambiosRepositorio cambiosRepositorio) {
        this.productoRepositorio = productoRepositorio;
        this.datosRepositorio = datosRepositorio;
        this.almacenRepositorio = almacenRepositorio;
        this.cambiosRepositorio = cambiosRepositorio;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Producto> obtenerProductosPorAlmacen(Long idAlmacen) {
        return productoRepositorio.findByAlmacenId(idAlmacen);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Producto obtenerProductoPorId(Long id) {
        Optional<Producto> producto = productoRepositorio.findById(Objects.requireNonNull(id, "id"));
        return producto.orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public Producto obtenerProductoPorIdConDetalles(Long id) {
        return productoRepositorio.findByIdConDetalles(Objects.requireNonNull(id, "id")).orElse(null);
    }
    
    @Override
    @Transactional
    public Producto guardarProducto(Producto producto) {
        return productoRepositorio.save(Objects.requireNonNull(producto, "producto"));
    }
    
    @Override
    @Transactional
    public void eliminarProducto(Long id) {
        // Poner en null la referencia a producto en los cambios antes de eliminar
        Long productoId = Objects.requireNonNull(id, "id");
        cambiosRepositorio.setProductoNullByProductoId(productoId);
        productoRepositorio.deleteById(productoId);
    }
    
    @Override
    @Transactional
    public Datos guardarDato(Datos dato) {
        return datosRepositorio.save(Objects.requireNonNull(dato, "dato"));
    }
    
    @Override
    @Transactional
    public void eliminarDatosPorProductoId(Long productoId) {
        datosRepositorio.deleteByProductoId(Objects.requireNonNull(productoId, "productoId"));
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Producto> obtenerTodosLosProductos() {
        return productoRepositorio.findAll();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Producto> obtenerProductosPorTienda(Long idTienda) {
        return productoRepositorio.findByAlmacenTiendaIdTienda(Objects.requireNonNull(idTienda, "idTienda"));
    }
    
    @Override
    @Transactional(readOnly = true)
    public int contarProductosPorAlmacen(Long idAlmacen) {
        return productoRepositorio.countByAlmacenId(Objects.requireNonNull(idAlmacen, "idAlmacen"));
    }
    
    @Override
    @Transactional
    public void eliminarProductosPorAlmacenId(Long idAlmacen) {
        // Obtenemos el almacén con sus productos
        Almacen almacen = almacenRepositorio.findById(Objects.requireNonNull(idAlmacen, "idAlmacen")).orElse(null);
        if (almacen == null) {
            return; // No hay nada que eliminar
        }
        
        // Creamos una copia de la lista para evitar ConcurrentModificationException
        List<Producto> productosAEliminar = new ArrayList<>(almacen.getProductos());
        
        // Eliminamos cada producto manualmente
        for (Producto producto : productosAEliminar) {
            eliminarProducto(producto.getId_producto());
        }
    }
    
    @Override
    @Transactional
    public Producto guardarProductoConDatos(Producto producto, List<Datos> especificaciones, List<Datos> componentes) {
        // Primero guardar el producto para obtener su ID
        Producto productoGuardado = productoRepositorio.save(Objects.requireNonNull(producto, "producto"));
        
        // Guardar especificaciones
        if (especificaciones != null) {
            for (Datos especificacion : especificaciones) {
                if (especificacion.getDescripcion() != null && !especificacion.getDescripcion().trim().isEmpty()) {
                    especificacion.setTipo(1); // Tipo 1 para especificaciones técnicas
                    especificacion.setProducto(productoGuardado);
                    datosRepositorio.save(especificacion);
                }
            }
        }
        
        // Guardar componentes
        if (componentes != null) {
            for (Datos componente : componentes) {
                if (componente.getDescripcion() != null && !componente.getDescripcion().trim().isEmpty()) {
                    componente.setTipo(0); // Tipo 0 para componentes compatibles
                    componente.setProducto(productoGuardado);
                    componente.setValor(null); // Asegurar que el valor sea nulo para componentes
                    datosRepositorio.save(componente);
                }
            }
        }
        
        return productoGuardado;
    }
    
    @Override
    @Transactional
    public Producto actualizarProductoConDatos(Long idProducto, Producto producto, Long idAlmacen,
                                               List<Datos> especificaciones, List<Datos> componentes) {
        producto.setId_producto(idProducto);
        producto.setAlmacen(almacenRepositorio.getReferenceById(Objects.requireNonNull(idAlmacen, "idAlmacen")));
        Producto productoGuardado = productoRepositorio.save(producto);

        // Obtener los datos actuales en la BD
        List<Datos> datosActuales = datosRepositorio.findByProductoId(idProducto);
        List<Long> idsNuevos = new ArrayList<>();

        // Unificar especificaciones y componentes
        if (especificaciones != null) {
            for (Datos especificacion : especificaciones) {
                if (especificacion.getDescripcion() != null && !especificacion.getDescripcion().trim().isEmpty()) {
                    especificacion.setTipo(1);
                    especificacion.setProducto(productoGuardado);
                    Datos guardado = datosRepositorio.save(especificacion);
                    if (guardado.getId_datos() != null) {
                        idsNuevos.add(guardado.getId_datos());
                    }
                }
            }
        }
        if (componentes != null) {
            for (Datos componente : componentes) {
                if (componente.getDescripcion() != null && !componente.getDescripcion().trim().isEmpty()) {
                    componente.setTipo(0);
                    componente.setProducto(productoGuardado);
                    componente.setValor(null);
                    Datos guardado = datosRepositorio.save(componente);
                    if (guardado.getId_datos() != null) {
                        idsNuevos.add(guardado.getId_datos());
                    }
                }
            }
        }

        // Eliminar los datos que ya no están en la nueva lista
        for (Datos datoActual : datosActuales) {
            Long datoId = datoActual.getId_datos();
            if (datoId != null && !idsNuevos.contains(datoId)) {
                datosRepositorio.deleteById(datoId);
            }
        }

        return productoRepositorio.findByIdConDetalles(idProducto).orElse(productoGuardado);
    }
}
