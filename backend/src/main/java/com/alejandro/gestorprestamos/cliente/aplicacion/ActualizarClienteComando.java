package com.alejandro.gestorprestamos.cliente.aplicacion;

import java.util.UUID;

public record ActualizarClienteComando(
    UUID id,
    String nombre,
    String primerApellido,
    String segundoApellido,
    String email,
    String telefono
) {
    
}
