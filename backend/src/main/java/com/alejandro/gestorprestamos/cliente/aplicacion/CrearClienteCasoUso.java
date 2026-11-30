package com.alejandro.gestorprestamos.cliente.aplicacion;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alejandro.gestorprestamos.cliente.dominio.Cliente;
import com.alejandro.gestorprestamos.cliente.dominio.RepositorioCliente;

@Service 
public class CrearClienteCasoUso {
    
    private final RepositorioCliente repositorioCliente;

    public CrearClienteCasoUso(RepositorioCliente repositorioCliente) {
        this.repositorioCliente = repositorioCliente;
    }

    @Transactional 
    public Cliente ejecutar(String nombre, String primerApellido, String segundoApellido, String tipoDocumento, String numeroDocumento, String email, String telefono) {
        if(repositorioCliente.existeNumeroDocumento(numeroDocumento))
            throw new IllegalArgumentException("Ya existe un cliente con ese número de documento");
        Cliente cliente = new Cliente(nombre, primerApellido, segundoApellido, tipoDocumento, numeroDocumento, email, telefono);
        return repositorioCliente.guardar(cliente);
    }
}
