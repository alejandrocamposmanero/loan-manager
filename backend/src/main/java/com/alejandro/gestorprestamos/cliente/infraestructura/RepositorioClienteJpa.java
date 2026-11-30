package com.alejandro.gestorprestamos.cliente.infraestructura;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.alejandro.gestorprestamos.cliente.dominio.Cliente;
import com.alejandro.gestorprestamos.cliente.dominio.RepositorioCliente;

@Repository 
public class RepositorioClienteJpa implements RepositorioCliente {

    private final ClienteJpaRepositorio jpa;

    public RepositorioClienteJpa(ClienteJpaRepositorio jpa) {
        this.jpa = jpa;
    }

    @Override
    public Cliente guardar(Cliente cliente) {
        ClienteEntidad entidad = new ClienteEntidad(cliente.getId(), cliente.getNombre(), cliente.getPrimerApellido(), cliente.getSegundoApellido(), cliente.getTipoDocumento(), cliente.getNumeroDocumento(), cliente.getEmail(), cliente.getTelefono(), cliente.getEstado(), cliente.getFechaCreacion(), cliente.getFechaActualizacion(), cliente.getVersion());
        return aDominio(jpa.save(entidad));
    }

    @Override
    public boolean existeNumeroDocumento(String numeroDocumento) {
        return jpa.existsByNumeroDocumento(numeroDocumento);
    }

    @Override
    public Optional<Cliente> buscarPorId(UUID id) {
        return jpa.findById(id).map(this::aDominio);
    }

    @Override
    public List<Cliente> listar() {
        return jpa.findAll().stream().map(this::aDominio).toList();
    }

    private Cliente aDominio(ClienteEntidad e) {
        return Cliente.reconstruir(e.getId(), e.getNombre(), e.getPrimerApellido(), e.getSegundoApellido(), e.getTipoDocumento(), e.getNumeroDocumento(), e.getEmail(), e.getTelefono(), e.getEstado(), e.getFechaCreacion(), e.getFechaActualizacion(), e.getVersion());
    }
}
