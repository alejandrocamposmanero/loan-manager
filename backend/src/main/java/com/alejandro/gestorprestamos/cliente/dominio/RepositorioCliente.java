package com.alejandro.gestorprestamos.cliente.dominio;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

@Repository 
public interface RepositorioCliente {
    
    Cliente guardar(Cliente cliente);

    boolean existeNumeroDocumento(String numeroDocumento);

    boolean existeNumeroYTipoDocumento(TipoDocumento tipoDocumento, String numeroDocumento);

    Optional<Cliente> buscarPorId(UUID id);

    List<Cliente> listar();
}
