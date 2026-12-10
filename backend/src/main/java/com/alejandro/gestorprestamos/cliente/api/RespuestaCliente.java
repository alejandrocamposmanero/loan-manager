package com.alejandro.gestorprestamos.cliente.api;

import java.time.LocalDate;
import java.util.UUID;

import com.alejandro.gestorprestamos.cliente.dominio.EstadoCliente;
import com.alejandro.gestorprestamos.cliente.dominio.TipoDocumento;

public record RespuestaCliente(
    UUID id,
    String nombre,
    String primerApellido,
    String segundoApellido,
    LocalDate fechaNacimiento,
    TipoDocumento tipoDocumento,
    String numeroDocumento,
    EstadoCliente estado,
    String email,
    String telefono
) {
    
}
