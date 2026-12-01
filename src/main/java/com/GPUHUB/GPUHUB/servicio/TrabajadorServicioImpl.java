package com.GPUHUB.GPUHUB.servicio;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.GPUHUB.GPUHUB.modelo.Tienda;
import com.GPUHUB.GPUHUB.modelo.Trabajador;
import com.GPUHUB.GPUHUB.repositorio.TrabajadorRepositorio;

@Service
public class TrabajadorServicioImpl implements TrabajadorServicio {

    private final TrabajadorRepositorio trabajadorRepositorio;

    public TrabajadorServicioImpl(TrabajadorRepositorio trabajadorRepositorio) {
        this.trabajadorRepositorio = trabajadorRepositorio;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existePorDni(String dni) {
        if (dni == null || dni.trim().isEmpty()) {
            return false;
        }
        String dniNormalizado = dni.trim().toUpperCase();
        return trabajadorRepositorio.findByDni(dniNormalizado).isPresent();
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean existePorTelefono(String telefono) {
        return trabajadorRepositorio.existsByTelefono(telefono);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<Trabajador> buscarPorTelefono(String telefono) {
        return trabajadorRepositorio.findByTelefono(telefono);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<Trabajador> buscarPorCorreo(String correo) {
        return trabajadorRepositorio.findByCorreo(correo);
    }
    
    @Override
    @Transactional
    public Trabajador guardar(Trabajador trabajador) {
        // Asegurarse de que la tienda esté asignada
        if (trabajador.getTienda() == null) {
            throw new RuntimeException("No se puede guardar un trabajador sin tienda asignada");
        }
        
        // Normalizar el DNI (eliminar espacios y convertir a mayúsculas)
        if (trabajador.getDni() != null) {
            String dniNormalizado = trabajador.getDni().trim().toUpperCase();
            trabajador.setDni(dniNormalizado);
        }
        return trabajadorRepositorio.save(trabajador);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Trabajador> listarTodos() {
        return trabajadorRepositorio.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Trabajador> listarPorTienda(Tienda tienda) {
        return trabajadorRepositorio.findByTienda(tienda);
    }
    

    
    @Override
    @Transactional(readOnly = true)
    public List<Trabajador> listarActivosPorTienda(Tienda tienda) {
        return trabajadorRepositorio.findByTiendaAndEstado(tienda, 1);
    }

    @Override
    @Transactional(readOnly = true)
    public Trabajador buscarPorId(Long id) {
        return trabajadorRepositorio.findById(Objects.requireNonNull(id, "id"))
                .orElseThrow(() -> new RuntimeException("Trabajador no encontrado con ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Trabajador> buscarPorDni(String dni) {
        return trabajadorRepositorio.findByDni(dni);
    }

    @Override
    @Transactional
    public Trabajador actualizar(Trabajador trabajador) {
        Objects.requireNonNull(trabajador, "trabajador");
        Long trabajadorId = Objects.requireNonNull(trabajador.getIdTrabajador(), "idTrabajador");
        if (!trabajadorRepositorio.existsById(trabajadorId)) {
            throw new RuntimeException("No se puede actualizar. Trabajador no encontrado con ID: " + trabajador.getIdTrabajador());
        }
        
        // Verificar si el DNI ya está en uso por otro trabajador
        trabajadorRepositorio.findByDni(trabajador.getDni())
                .ifPresent(t -> {
                    if (!t.getIdTrabajador().equals(trabajador.getIdTrabajador())) {
                        throw new RuntimeException("El DNI ya está en uso por otro trabajador");
                    }
                });
        
        // Verificar si el teléfono ya está en uso por otro trabajador
        trabajadorRepositorio.findByTelefono(trabajador.getTelefono())
                .ifPresent(t -> {
                    if (!t.getIdTrabajador().equals(trabajador.getIdTrabajador())) {
                        throw new RuntimeException("El teléfono ya está en uso por otro trabajador");
                    }
                });
        
        return trabajadorRepositorio.save(Objects.requireNonNull(trabajador, "trabajador"));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("El ID del trabajador no puede ser nulo");
        }
        
        if (!trabajadorRepositorio.existsById(id)) {
            throw new RuntimeException("No se encontró el trabajador con ID: " + id);
        }
        
        trabajadorRepositorio.deleteById(id);
    }


}
