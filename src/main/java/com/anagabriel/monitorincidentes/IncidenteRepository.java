package com.anagabriel.monitorincidentes;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IncidenteRepository extends JpaRepository<Incidente, Long> {

    List<Incidente> findByEstado(Estado estado);

    boolean existsByTituloIgnoreCaseAndServidorIgnoreCaseAndEstadoNot(String titulo, String servidor, Estado estado);
}
