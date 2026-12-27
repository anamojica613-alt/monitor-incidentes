package com.anagabriel.monitorincidentes;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface IncidenteRepository extends JpaRepository<Incidente, Long> {

    // locate busca el texto tal cual: "%" y "_" no actúan como comodines.
    @Query("""
            select i from Incidente i
            where (:estado is null or i.estado = :estado)
              and (locate(lower(:texto), lower(i.titulo)) > 0
                   or locate(lower(:texto), lower(i.servidor)) > 0
                   or :texto = '')
              and (:vencidos = false
                   or (i.estado = com.anagabriel.monitorincidentes.Estado.CERRADO
                       and i.fechaCierre > i.fechaLimite)
                   or (i.estado <> com.anagabriel.monitorincidentes.Estado.CERRADO
                       and i.fechaLimite < :ahora))
            order by i.id
            """)
    Page<Incidente> buscar(@Param("estado") Estado estado, @Param("texto") String texto,
                           @Param("vencidos") boolean vencidos, @Param("ahora") Instant ahora,
                           Pageable pageable);

    boolean existsByTituloIgnoreCaseAndServidorRegistradoIdAndEstadoNot(String titulo, Long servidorId, Estado estado);

    long countByEstado(Estado estado);

    long countByPrioridad(Prioridad prioridad);

    // Misma regla que el "vencidos" de buscar(), para que las cifras del resumen coincidan.
    @Query("""
            select count(i) from Incidente i
            where (i.estado = com.anagabriel.monitorincidentes.Estado.CERRADO
                   and i.fechaCierre > i.fechaLimite)
               or (i.estado <> com.anagabriel.monitorincidentes.Estado.CERRADO
                   and i.fechaLimite < :ahora)
            """)
    long contarVencidos(@Param("ahora") Instant ahora);
}
