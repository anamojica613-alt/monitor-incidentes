package com.anagabriel.monitorincidentes;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    boolean existsByNombreUsuario(String nombreUsuario);

    boolean existsByRol(Rol rol);

    Optional<Usuario> findByNombreUsuario(String nombreUsuario);

    List<Usuario> findAllByOrderByNombreUsuario();
}
