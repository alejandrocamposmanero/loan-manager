package com.alejandro.gestorprestamos.cliente.aplicacion;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alejandro.gestorprestamos.cliente.dominio.Cliente;
import com.alejandro.gestorprestamos.cliente.dominio.RepositorioCliente;
import com.alejandro.gestorprestamos.cliente.dominio.excepcion.ClienteNoEncontradoExcepcion;

@Service 
public class ActualizarClienteCasoUso {

    private final RepositorioCliente repositorioCliente;

    private static final Logger log = LoggerFactory.getLogger(ActualizarClienteCasoUso.class);

    public ActualizarClienteCasoUso(RepositorioCliente repositorioCliente) {
        this.repositorioCliente = repositorioCliente;
    }

    @Transactional 
    public Cliente ejecutar(ActualizarClienteComando comando) {
        log.debug("Iniciando actualización del cliente. clienteId={}", comando.id());
        if(repositorioCliente.buscarPorId(comando.id()).isEmpty()) {
            log.warn("Actualización del cliente rechazada. clienteId={} motivo=CLIENTE_NO_EXISTE", comando.id());
            throw new ClienteNoEncontradoExcepcion("No existe ese cliente");
        }
        Cliente cliente = repositorioCliente.buscarPorId(comando.id()).get();
        cliente.modificarDatos(comando.nombre(), comando.primerApellido(), comando.segundoApellido(), comando.email(), comando.telefono());
        Cliente clienteGuardado = repositorioCliente.guardar(cliente);
        log.info("Cliente actualizado correctamente. clienteId={}", clienteGuardado.getId());
        return clienteGuardado;
    }
}
