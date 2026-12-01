package com.GPUHUB.GPUHUB.servicio;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.GPUHUB.GPUHUB.modelo.Almacen;
import com.GPUHUB.GPUHUB.repositorio.AlmacenRepositorio;

@Service
public class AlmacenServicio {

    private final AlmacenRepositorio almacenRepositorio;

    public AlmacenServicio(AlmacenRepositorio almacenRepositorio) {
        this.almacenRepositorio = almacenRepositorio;
    }
    
    public List<Almacen> obtenerTodosLosAlmacenes() {
        return almacenRepositorio.findAll();
    }
    
    public List<Almacen> obtenerAlmacenesPorTienda(Long idTienda) {
        return almacenRepositorio.findByTiendaIdTienda(Objects.requireNonNull(idTienda, "idTienda"));
    }
    
    public Almacen obtenerAlmacenPorId(Long id) {
        Optional<Almacen> almacen = almacenRepositorio.findById(Objects.requireNonNull(id, "id"));
        return almacen.orElse(null);
    }
    
    public Almacen guardarAlmacen(Almacen almacen) {
        return almacenRepositorio.save(Objects.requireNonNull(almacen, "almacen"));
    }
    
    @Transactional
    public void eliminarAlmacen(Long id) {
        Almacen almacen = obtenerAlmacenPorId(id);
        if (almacen == null) {
            throw new RuntimeException("Almacén no encontrado con ID: " + id);
        }
        // Eliminar el almacén directamente, JPA y la base de datos harán el cascade
        almacenRepositorio.delete(almacen);
    }
}
