package com.alejandro.gestorprestamos.cliente.api;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.alejandro.gestorprestamos.cliente.aplicacion.ActualizarClienteComando;
import com.alejandro.gestorprestamos.cliente.aplicacion.ActualizarDocumentacionClienteComando;
import com.alejandro.gestorprestamos.cliente.aplicacion.CrearClienteComando;
import com.alejandro.gestorprestamos.cliente.dominio.Cliente;

@Component 
public class MapeadorClienteApi {
    
    public RespuestaCliente aRespuesta(Cliente cliente) {
        return new RespuestaCliente(
            cliente.getId(), 
            cliente.getNombre(), 
            cliente.getPrimerApellido(),
            cliente.getSegundoApellido(), 
            cliente.getFechaNacimiento(), 
            cliente.getTipoDocumento(), 
            cliente.getNumeroDocumento(), 
            cliente.getEstado(), 
            cliente.getEmail(), 
            cliente.getTelefono()
        );
    }

    public CrearClienteComando aComandoCrear(PeticionCrearCliente peticion) {
        return new CrearClienteComando(
            peticion.nombre(), 
            peticion.primerApellido(), 
            peticion.segundoApellido(), 
            peticion.fechaNacimiento(), 
            peticion.tipoDocumento(), 
            peticion.numeroDocumento(), 
            peticion.email(), 
            peticion.telefono()
        );
    }

    public ActualizarClienteComando aComandoActualizar(UUID id, PeticionActualizarCliente peticion) {
        return new ActualizarClienteComando(
            id, 
            peticion.nombre(), 
            peticion.primerApellido(), 
            peticion.segundoApellido(), 
            peticion.email(), 
            peticion.telefono()
        );
    }

    public ActualizarDocumentacionClienteComando aComandoActualizarDocumentacion(UUID id, PeticionActualizarDocumentacionCliente peticion) {
        return new ActualizarDocumentacionClienteComando(
            id,
            peticion.tipoDocumento(),
            peticion.numeroDocumento()
        );
    }
}
