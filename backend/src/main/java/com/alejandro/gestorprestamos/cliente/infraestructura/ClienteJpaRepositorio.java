package com.alejandro.gestorprestamos.cliente.infraestructura;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteJpaRepositorio extends JpaRepository<ClienteEntidad, UUID> {

    boolean existsByNumeroDocumento(String numeroDocumento);
}
