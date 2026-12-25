package com.anagabriel.monitorincidentes;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class ServidorService {

    private final ServidorRepository repositorio;
    private final ClienteRepository clientes;

    public ServidorService(ServidorRepository repositorio, ClienteRepository clientes) {
        this.repositorio = repositorio;
        this.clientes = clientes;
    }

    @Transactional(readOnly = true)
    public List<ServidorRespuesta> listar() {
        return repositorio.listarConCliente().stream()
                .map(this::aRespuesta)
                .toList();
    }

    public ServidorRespuesta crear(NuevoServidor datos) {
        String nombre = datos.nombre().strip();
        Cliente cliente = clientes.findById(datos.clienteId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cliente no existe"));
        if (repositorio.existsByClienteIdAndNombreIgnoreCase(cliente.getId(), nombre)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un servidor con ese nombre para ese cliente");
        }
        Servidor servidor = new Servidor();
        servidor.setNombre(nombre);
        servidor.setCliente(cliente);
        try {
            // saveAndFlush obliga a enviar el INSERT ya, dentro de este try.
            // Con solo save(), Spring lo manda al terminar el método, fuera de aquí.
            return aRespuesta(repositorio.saveAndFlush(servidor));
        } catch (DataIntegrityViolationException e) {
            // Dos peticiones a la vez pasaron el "exists" de arriba; el índice de la base
            // es quien de verdad lo impide.
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un servidor con ese nombre para ese cliente");
        }
    }

    private ServidorRespuesta aRespuesta(Servidor servidor) {
        return new ServidorRespuesta(servidor.getId(), servidor.getNombre(),
                servidor.getCliente().getId(), servidor.getCliente().getNombre());
    }
}
