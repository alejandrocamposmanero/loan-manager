package com.alejandro.gestorprestamos.cliente.infraestructura;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.alejandro.gestorprestamos.cliente.dominio.TipoDocumento;

public interface ClienteJpaRepositorio extends JpaRepository<EntidadClienteJpa, UUID>, JpaSpecificationExecutor<EntidadClienteJpa> {

    boolean existsByNumeroDocumento(String numeroDocumento);

    boolean existsByTipoDocumentoAndNumeroDocumento(TipoDocumento tipoDocumento, String numeroDocumento);
}
