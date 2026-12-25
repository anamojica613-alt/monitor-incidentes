package com.anagabriel.monitorincidentes;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    List<Cliente> findAllByOrderByNombre();

    boolean existsByNombreIgnoreCase(String nombre);
}
