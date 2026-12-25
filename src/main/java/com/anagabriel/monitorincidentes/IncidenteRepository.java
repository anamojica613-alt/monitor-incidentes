package com.anagabriel.monitorincidentes;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IncidenteRepository extends JpaRepository<Incidente, Long> {

    // locate busca el texto tal cual: "%" y "_" no actúan como comodines.
    @Query("""
            select i from Incidente i
            where (:estado is null or i.estado = :estado)
              and (locate(lower(:texto), lower(i.titulo)) > 0
                   or locate(lower(:texto), lower(i.servidor)) > 0
                   or :texto = '')
            order by i.id
            """)
    Page<Incidente> buscar(@Param("estado") Estado estado, @Param("texto") String texto, Pageable pageable);

    boolean existsByTituloIgnoreCaseAndServidorRegistradoIdAndEstadoNot(String titulo, Long servidorId, Estado estado);
}
