package com.anagabriel.monitorincidentes;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AplicacionRepository extends JpaRepository<Aplicacion, Long> {

    boolean existsByServidorIdAndNombreIgnoreCase(Long servidorId, String nombre);

    @Query("select a from Aplicacion a join fetch a.servidor join fetch a.responsable order by a.nombre")
    List<Aplicacion> listarConServidorYResponsable();
}
