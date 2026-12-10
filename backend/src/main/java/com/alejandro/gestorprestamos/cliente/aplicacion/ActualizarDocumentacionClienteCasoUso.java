package com.alejandro.gestorprestamos.cliente.aplicacion;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.alejandro.gestorprestamos.cliente.dominio.Cliente;
import com.alejandro.gestorprestamos.cliente.dominio.RepositorioCliente;
import com.alejandro.gestorprestamos.cliente.dominio.excepcion.ClienteNoEncontradoExcepcion;

import jakarta.transaction.Transactional;

@Service 
public class ActualizarDocumentacionClienteCasoUso {
    
    private final RepositorioCliente repositorioCliente;

    private static final Logger log = LoggerFactory.getLogger(ActualizarDocumentacionClienteCasoUso.class);

    public ActualizarDocumentacionClienteCasoUso(RepositorioCliente repositorioCliente) {
        this.repositorioCliente = repositorioCliente;
    }

    @Transactional 
    public Cliente ejecutar(ActualizarDocumentacionClienteComando comando) {
        log.debug("Iniciando actualización de la documentación del cliente. clienteId={}", comando.id());
        if(repositorioCliente.buscarPorId(comando.id()).isEmpty()) {
            log.warn("Actualización de la documentación del cliente rechazada. clienteId={} motivo=CLIENTE_NO_EXISTE", comando.id());
            throw new ClienteNoEncontradoExcepcion("No existe ese cliente");
        }
        Cliente cliente = repositorioCliente.buscarPorId(comando.id()).get();
        cliente.modificarDocumentacion(comando.tipoDocumento(), comando.numeroDocumento());
        Cliente clienteGuardado = repositorioCliente.guardar(cliente);
        log.info("Documentación de cliente actualizada correctamente. clienteId={}", clienteGuardado.getId());
        return clienteGuardado;
    }
}
