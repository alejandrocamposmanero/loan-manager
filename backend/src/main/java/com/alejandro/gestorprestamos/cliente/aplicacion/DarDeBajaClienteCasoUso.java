package com.alejandro.gestorprestamos.cliente.aplicacion;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alejandro.gestorprestamos.cliente.dominio.Cliente;
import com.alejandro.gestorprestamos.cliente.dominio.RepositorioCliente;
import com.alejandro.gestorprestamos.cliente.dominio.excepcion.ClienteNoEncontradoExcepcion;
import com.alejandro.gestorprestamos.cliente.dominio.excepcion.EstadoNoPermitidoExcepcion;

@Service 
public class DarDeBajaClienteCasoUso {

    private final RepositorioCliente repositorioCliente;

    private static final Logger log = LoggerFactory.getLogger(DarDeBajaClienteCasoUso.class);

    public DarDeBajaClienteCasoUso(RepositorioCliente repositorioCliente) {
        this.repositorioCliente = repositorioCliente;
    }

    @Transactional 
    public Cliente ejecutar(UUID id) {
        log.debug("Iniciando desactivación de cliente. clienteId={}", id);
        if (repositorioCliente.buscarPorId(id).isEmpty()) {
            log.warn("Desctivación del cliente rechazada. clienteId={} motivo=CLIENTE_NO_EXISTE", id);
            throw new ClienteNoEncontradoExcepcion("No existe un cliente con ese identificador");
        }
        Cliente cliente = repositorioCliente.buscarPorId(id).get();
        if (!cliente.estaActivo()) {
            log.warn("Desactivación del cliente rechazada. clienteId={} motivo=CLIENTE_YA_INACTIVO", id);
            throw new EstadoNoPermitidoExcepcion("El cliente ya está inactivo, no se puede volver a desactivar");
        }
        cliente.darDeBaja();
        Cliente clienteGuardado = repositorioCliente.guardar(cliente);
        log.info("Desactivación de cliente completada correctamente. clienteId={}", id);
        return clienteGuardado;
    }
}