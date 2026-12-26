package com.anagabriel.monitorincidentes;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    boolean existsByNombreUsuario(String nombreUsuario);

    List<Usuario> findAllByOrderByNombreUsuario();
}
