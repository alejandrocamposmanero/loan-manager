package com.alejandro.gestorprestamos.cliente.aplicacion;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alejandro.gestorprestamos.cliente.dominio.Cliente;
import com.alejandro.gestorprestamos.cliente.dominio.FiltroCliente;
import com.alejandro.gestorprestamos.cliente.dominio.RepositorioCliente;
import com.alejandro.gestorprestamos.cliente.dominio.excepcion.ClienteNoEncontradoExcepcion;

@Service 
public class ConsultarClientesCasoUso {

    private final RepositorioCliente repositorioCliente;

    public ConsultarClientesCasoUso(RepositorioCliente repositorioCliente) {
        this.repositorioCliente = repositorioCliente;
    }

    @Transactional(readOnly = true)
    public Page<Cliente> listar(FiltroCliente filtros, Pageable pageable) { 
        return repositorioCliente.listar(filtros, pageable);
    }

    @Transactional(readOnly = true)
    public Cliente buscarPorId(UUID id) {
        return repositorioCliente.buscarPorId(id).orElseThrow(() -> new ClienteNoEncontradoExcepcion("Cliente no encontrado"));
    }
}
