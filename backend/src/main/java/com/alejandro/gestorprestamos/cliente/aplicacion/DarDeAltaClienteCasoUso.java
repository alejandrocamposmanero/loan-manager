package com.alejandro.gestorprestamos.cliente.aplicacion;

import java.util.NoSuchElementException;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alejandro.gestorprestamos.cliente.dominio.Cliente;
import com.alejandro.gestorprestamos.cliente.dominio.RepositorioCliente;

@Service 
public class DarDeAltaClienteCasoUso {

    private final RepositorioCliente repositorioCliente;

    public DarDeAltaClienteCasoUso(RepositorioCliente repositorioCliente) {
        this.repositorioCliente = repositorioCliente;
    }

    @Transactional 
    public Cliente ejecutar(UUID id) {
        Cliente cliente = repositorioCliente.buscarPorId(id).orElseThrow(() -> new NoSuchElementException("Cliente no encontrado"));
        cliente.darDeAlta();
        return repositorioCliente.guardar(cliente);
    }
}
