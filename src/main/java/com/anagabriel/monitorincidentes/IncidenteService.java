package com.anagabriel.monitorincidentes;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@Transactional
public class IncidenteService {

    private final IncidenteRepository repositorio;
    private final ServidorRepository servidores;
    private final AplicacionRepository aplicaciones;
    private final HistorialIncidenteRepository historiales;
    private final ApplicationEventPublisher eventos;

    public IncidenteService(IncidenteRepository repositorio, ServidorRepository servidores,
                             AplicacionRepository aplicaciones, HistorialIncidenteRepository historiales,
                             ApplicationEventPublisher eventos) {
        this.repositorio = repositorio;
        this.servidores = servidores;
        this.aplicaciones = aplicaciones;
        this.historiales = historiales;
        this.eventos = eventos;
    }

    @Transactional(readOnly = true)
    public Page<Incidente> listar(Estado estado, String q, boolean vencidos, int pagina, int tamano) {
        if (pagina < 0 || tamano < 1 || tamano > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La página no puede ser negativa y el tamaño va de 1 a 100");
        }
        return repositorio.buscar(estado, q.strip(), vencidos, ahora(), PageRequest.of(pagina, tamano));
    }

    @Transactional(readOnly = true)
    public Incidente obtener(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe"));
    }

    public Incidente crear(NuevoIncidente datos, String autor) {
        String titulo = datos.titulo().strip();
        Servidor servidor = servidores.findById(datos.servidorId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "El servidor no existe"));
        if (repositorio.existsByTituloIgnoreCaseAndServidorRegistradoIdAndEstadoNot(
                titulo, servidor.getId(), Estado.CERRADO)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un incidente sin cerrar igual");
        }
        Incidente incidente = new Incidente();
        incidente.setTitulo(titulo);
        if (datos.observacion() != null && !datos.observacion().isBlank()) {
            incidente.setObservacion(datos.observacion().strip());
        }
        incidente.setServidor(servidor.getNombre());
        incidente.setServidorRegistrado(servidor);
        if (datos.aplicacionId() != null) {
            Aplicacion aplicacion = aplicaciones.findById(datos.aplicacionId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "La aplicación no existe"));
            if (!aplicacion.getServidor().getId().equals(servidor.getId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La aplicación no es de ese servidor");
            }
            incidente.setAplicacion(aplicacion);
        }
        incidente.setPrioridad(Prioridad.segunTitulo(titulo));
        incidente.setFechaCreacion(ahora());
        incidente.setFechaLimite(incidente.getFechaCreacion().plus(incidente.getPrioridad().getPlazo()));
        Incidente guardado;
        try {
            // saveAndFlush obliga a enviar el INSERT ya, dentro de este try.
            // Con solo save(), Spring lo manda al terminar el método, fuera de aquí.
            guardado = repositorio.saveAndFlush(incidente);
        } catch (DataIntegrityViolationException e) {
            // Dos peticiones a la vez pasaron el "exists" de arriba; el índice de la base
            // es quien de verdad lo impide.
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un incidente sin cerrar igual");
        }
        // Recién aquí existe de verdad el incidente, con su id.
        registrar(guardado, Accion.CREADO, null, autor);
        // El cliente es una relación perezosa: se resuelve aquí, todavía dentro de la transacción,
        // porque el aviso se atiende después del commit, cuando ya no se puede cargar.
        eventos.publishEvent(new IncidenteCreado(guardado.getId(), guardado.getTitulo(), guardado.getPrioridad(),
                servidor.getNombre(), servidor.getCliente().getNombre()));
        return guardado;
    }

    public Incidente asignar(Long id, String responsable, String autor) {
        if (responsable.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El responsable es obligatorio");
        }
        Incidente incidente = buscarSinCerrar(id);
        incidente.setResponsable(responsable);
        incidente.setEstado(Estado.ASIGNADO);
        Incidente guardado = repositorio.save(incidente);
        registrar(guardado, Accion.ASIGNADO, responsable, autor);
        return guardado;
    }

    public Incidente cerrar(Long id, String solucion, String autor) {
        if (solucion.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La solución es obligatoria");
        }
        // La solución se guarda en historial_incidente.detalle, que es varchar(255).
        if (solucion.strip().length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La solución admite hasta 255 caracteres");
        }
        Incidente incidente = buscarSinCerrar(id);
        incidente.setEstado(Estado.CERRADO);
        incidente.setFechaCierre(ahora());
        Incidente guardado = repositorio.save(incidente);
        registrar(guardado, Accion.CERRADO, solucion.strip(), autor);
        return guardado;
    }

    @Transactional(readOnly = true)
    public List<CambioRespuesta> historial(Long id) {
        if (!repositorio.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe");
        }
        return historiales.findByIncidenteIdOrderByFechaAscIdAsc(id).stream()
                .map(h -> new CambioRespuesta(h.getAccion(), h.getDetalle(), h.getFecha(), h.getAutor()))
                .toList();
    }

    // El detalle guarda el responsable al asignar y la solución al cerrar; crear va sin detalle.
    private void registrar(Incidente incidente, Accion accion, String detalle, String autor) {
        HistorialIncidente cambio = new HistorialIncidente();
        cambio.setIncidente(incidente);
        cambio.setAccion(accion);
        cambio.setDetalle(detalle);
        cambio.setAutor(autor);
        cambio.setFecha(ahora());
        historiales.save(cambio);
    }

    // La base guarda microsegundos; así la respuesta y la base coinciden.
    private static Instant ahora() {
        return Instant.now().truncatedTo(ChronoUnit.MICROS);
    }

    private Incidente buscarSinCerrar(Long id) {
        Incidente incidente = repositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe"));
        if (incidente.getEstado() == Estado.CERRADO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya está cerrado");
        }
        return incidente;
    }
}
