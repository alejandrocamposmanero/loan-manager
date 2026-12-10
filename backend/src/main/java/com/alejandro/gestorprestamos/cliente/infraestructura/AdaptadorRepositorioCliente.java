package com.alejandro.gestorprestamos.cliente.infraestructura;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.alejandro.gestorprestamos.cliente.dominio.Cliente;
import com.alejandro.gestorprestamos.cliente.dominio.RepositorioCliente;
import com.alejandro.gestorprestamos.cliente.dominio.TipoDocumento;

@Repository 
public class AdaptadorRepositorioCliente implements RepositorioCliente {

    private final ClienteJpaRepositorio jpa;
    private final MapeadorClientePersistencia mapper;

    public AdaptadorRepositorioCliente(ClienteJpaRepositorio jpa, MapeadorClientePersistencia mapper) {
        this.jpa = jpa;
        this.mapper = mapper;
    }

    @Override
    public Cliente guardar(Cliente cliente) {
        EntidadClienteJpa entidad = new EntidadClienteJpa(
            cliente.getId(), 
            cliente.getNombre(), 
            cliente.getPrimerApellido(),
            cliente.getSegundoApellido(), 
            cliente.getFechaNacimiento(), 
            cliente.getTipoDocumento(), 
            cliente.getNumeroDocumento(), 
            cliente.getEmail(), 
            cliente.getTelefono(), 
            cliente.getEstado(), 
            cliente.getFechaCreacion(), 
            cliente.getFechaActualizacion(), 
            cliente.getVersion()
        );
        return mapper.aDominio(jpa.save(entidad));
    }

    @Override
    public boolean existeNumeroDocumento(String numeroDocumento) {
        return jpa.existsByNumeroDocumento(numeroDocumento);
    }

    @Override
    public boolean existeNumeroYTipoDocumento(TipoDocumento tipoDocumento, String numeroDocumento) {
        return jpa.existsByTipoDocumentoAndNumeroDocumento(tipoDocumento, numeroDocumento);
    }

    @Override
    public Optional<Cliente> buscarPorId(UUID id) {
        return jpa.findById(id).map(mapper::aDominio);
    }

    @Override
    public List<Cliente> listar() {
        return jpa.findAll().stream().map(mapper::aDominio).toList();
    }
}
