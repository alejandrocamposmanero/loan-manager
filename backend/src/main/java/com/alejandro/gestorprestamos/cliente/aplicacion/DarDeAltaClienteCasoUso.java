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
public class DarDeAltaClienteCasoUso {

    private final RepositorioCliente repositorioCliente;

    private static final Logger log = LoggerFactory.getLogger(DarDeAltaClienteCasoUso.class);

    public DarDeAltaClienteCasoUso(RepositorioCliente repositorioCliente) {
        this.repositorioCliente = repositorioCliente;
    }

    @Transactional 
    public Cliente ejecutar(UUID id) {
        log.debug("Iniciando activación de cliente. clienteId={}", id);
        if (repositorioCliente.buscarPorId(id).isEmpty()) {
            log.warn("Activación del cliente rechazada. clienteId={} motivo=CLIENTE_NO_EXISTE", id);
            throw new ClienteNoEncontradoExcepcion("No existe un cliente con ese identificador");
        }
        Cliente cliente = repositorioCliente.buscarPorId(id).get();
        if (cliente.estaActivo()) {
            log.warn("Activación del cliente rechazada. clienteId={} motivo=CLIENTE_YA_ACTIVO", id);
            throw new EstadoNoPermitidoExcepcion("El cliente ya está activo, no se puede volver a activar");
        }
        cliente.darDeAlta();
        Cliente clienteGuardado = repositorioCliente.guardar(cliente);
        log.info("Activación de cliente completada correctamente. clienteId={}", id);
        return clienteGuardado;
    }
}
