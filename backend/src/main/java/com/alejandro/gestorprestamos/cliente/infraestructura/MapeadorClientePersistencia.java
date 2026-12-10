package com.alejandro.gestorprestamos.cliente.infraestructura;

import org.springframework.stereotype.Component;

import com.alejandro.gestorprestamos.cliente.dominio.Cliente;

@Component 
public class MapeadorClientePersistencia {

    public EntidadClienteJpa aEntidad(Cliente cliente) {
        EntidadClienteJpa entidad = new EntidadClienteJpa();
        entidad.setId(cliente.getId());
        entidad.setNombre(cliente.getNombre());
        entidad.setPrimerApellido(cliente.getPrimerApellido());
        entidad.setSegundoApellido(cliente.getSegundoApellido());
        entidad.setFechaNacimiento(cliente.getFechaNacimiento());
        entidad.setTipoDocumento(cliente.getTipoDocumento());
        entidad.setNumeroDocumento(cliente.getNumeroDocumento());
        entidad.setEmail(cliente.getEmail());
        entidad.setTelefono(cliente.getTelefono());
        entidad.setEstado(cliente.getEstado());
        entidad.setFechaCreacion(cliente.getFechaCreacion());
        entidad.setFechaActualizacion(cliente.getFechaActualizacion());
        entidad.setVersion(cliente.getVersion());
        return entidad;
    }

    public Cliente aDominio(EntidadClienteJpa entidad) {
        return Cliente.reconstruir(
            entidad.getId(), 
            entidad.getNombre(), 
            entidad.getPrimerApellido(), 
            entidad.getSegundoApellido(),
            entidad.getFechaNacimiento(),
            entidad.getTipoDocumento(), 
            entidad.getNumeroDocumento(), 
            entidad.getEmail(), 
            entidad.getTelefono(), 
            entidad.getEstado(), 
            entidad.getFechaCreacion(), 
            entidad.getFechaActualizacion(), 
            entidad.getVersion()
        );
    }
}
