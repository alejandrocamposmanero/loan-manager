package com.alejandro.gestorprestamos.cliente.aplicacion;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alejandro.gestorprestamos.cliente.dominio.Cliente;
import com.alejandro.gestorprestamos.cliente.dominio.RepositorioCliente;
import com.alejandro.gestorprestamos.cliente.dominio.excepcion.DocumentoClienteDuplicadoExcepcion;

@Service 
public class CrearClienteCasoUso {

    private static final Logger log = LoggerFactory.getLogger(CrearClienteCasoUso.class);
    
    private final RepositorioCliente repositorioCliente;

    public CrearClienteCasoUso(RepositorioCliente repositorioCliente) {
        this.repositorioCliente = repositorioCliente;
    }

    @Transactional 
    public Cliente ejecutar(CrearClienteComando comando) {
        log.debug("Iniciando creación de cliente");
        if(repositorioCliente.existeNumeroYTipoDocumento(comando.tipoDocumento(), comando.numeroDocumento())) {
            log.warn("Creación de cliente rechazada. motivo=DOCUMENTO_DUPLICADO");
            throw new DocumentoClienteDuplicadoExcepcion("Ya existe un cliente con ese número de documento");
        }
        Cliente cliente = new Cliente(
            comando.nombre(), 
            comando.primerApellido(), 
            comando.segundoApellido(), 
            comando.fechaNacimiento(), 
            comando.tipoDocumento(), 
            comando.numeroDocumento(), 
            comando.email(), 
            comando.telefono()
        );
        Cliente clienteGuardado = repositorioCliente.guardar(cliente);
        log.info("Cliente creado correctamente. clienteId={}", clienteGuardado.getId());
        return clienteGuardado;
    }
}
