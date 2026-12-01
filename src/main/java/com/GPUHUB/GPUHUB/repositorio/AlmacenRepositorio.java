package com.GPUHUB.GPUHUB.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.GPUHUB.GPUHUB.modelo.Almacen;

@Repository
public interface AlmacenRepositorio extends JpaRepository<Almacen, Long> {
    List<Almacen> findByTiendaIdTienda(Long idTienda);
}
