package com.GPUHUB.GPUHUB.repositorio;

import com.GPUHUB.GPUHUB.modelo.TokenRestablecimiento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TokenRestablecimientoRepositorio extends JpaRepository<TokenRestablecimiento, Long> {
    Optional<TokenRestablecimiento> findByTokenHash(String tokenHash);
    void deleteByUsuario_IdUsuario(Long idUsuario);
}
