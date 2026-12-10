package com.alejandro.gestorprestamos.cliente.aplicacion;

import java.time.LocalDate;

import com.alejandro.gestorprestamos.cliente.dominio.TipoDocumento;

public record CrearClienteComando(
    String nombre,
    String primerApellido,
    String segundoApellido,
    LocalDate fechaNacimiento,
    TipoDocumento tipoDocumento,
    String numeroDocumento,
    String email,
    String telefono
) {
}
