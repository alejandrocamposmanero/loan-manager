package com.alejandro.gestorprestamos.cliente.dominio;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository 
public interface RepositorioCliente {
    
    Cliente guardar(Cliente cliente);

    boolean existeNumeroDocumento(String numeroDocumento);

    boolean existeNumeroYTipoDocumento(TipoDocumento tipoDocumento, String numeroDocumento);

    Optional<Cliente> buscarPorId(UUID id);

    Page<Cliente> listar(FiltroCliente filtros, Pageable pageable);
}
