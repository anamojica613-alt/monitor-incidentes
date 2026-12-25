package com.anagabriel.monitorincidentes;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ServidorRepository extends JpaRepository<Servidor, Long> {

    boolean existsByClienteIdAndNombreIgnoreCase(Long clienteId, String nombre);

    @Query("select s from Servidor s join fetch s.cliente order by s.nombre")
    List<Servidor> listarConCliente();
}
