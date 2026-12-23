package com.anagabriel.monitorincidentes;

import org.springframework.data.jpa.repository.JpaRepository;

public interface IncidenteRepository extends JpaRepository<Incidente, Long> {

    boolean existsByTituloIgnoreCaseAndServidorIgnoreCaseAndEstadoNot(String titulo, String servidor, Estado estado);
}
