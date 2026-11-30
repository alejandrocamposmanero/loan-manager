package com.alejandro.gestorprestamos.cliente.aplicacion;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alejandro.gestorprestamos.cliente.dominio.Cliente;
import com.alejandro.gestorprestamos.cliente.dominio.RepositorioCliente;

@Service 
public class ConsultarClientesCasoUso {

    private final RepositorioCliente repositorioCliente;

    public ConsultarClientesCasoUso(RepositorioCliente repositorioCliente) {
        this.repositorioCliente = repositorioCliente;
    }

    @Transactional(readOnly = true)
    public List<Cliente> listar() { 
        return repositorioCliente.listar();
    }

    @Transactional(readOnly = true)
    public Cliente buscarPorId(UUID id) {
        return repositorioCliente.buscarPorId(id).orElseThrow(() -> new NoSuchElementException("Cliente no encontrado"));
    }
}
