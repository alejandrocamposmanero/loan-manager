package com.alejandro.gestorprestamos.cliente.api;

import java.util.UUID;

import com.alejandro.gestorprestamos.cliente.dominio.EstadoCliente;

public record RespuestaCliente(

    UUID id,
    String nombre,
    String primerApellido,
    String segundoApellido,
    String tipoDocumento,
    String numeroDocumento,
    EstadoCliente estado
) {
    
}
