package com.alejandro.gestorprestamos.cliente.infraestructura;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.alejandro.gestorprestamos.cliente.dominio.TipoDocumento;

public interface ClienteJpaRepositorio extends JpaRepository<EntidadClienteJpa, UUID> {

    boolean existsByNumeroDocumento(String numeroDocumento);

    boolean existsByTipoDocumentoAndNumeroDocumento(TipoDocumento tipoDocumento, String numeroDocumento);
}
