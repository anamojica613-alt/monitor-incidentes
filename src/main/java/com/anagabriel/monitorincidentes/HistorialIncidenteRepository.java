package com.anagabriel.monitorincidentes;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistorialIncidenteRepository extends JpaRepository<HistorialIncidente, Long> {

    List<HistorialIncidente> findByIncidenteIdOrderByFechaAscIdAsc(Long incidenteId);
}
