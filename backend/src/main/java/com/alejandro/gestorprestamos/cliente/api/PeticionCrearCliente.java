package com.alejandro.gestorprestamos.cliente.api;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record PeticionCrearCliente(
    
    @NotBlank 
    String nombre,

    @NotBlank 
    String primerApellido,

    String segundoApellido,

    @NotBlank 
    String tipoDocumento,

    @NotBlank 
    String numeroDocumento,

    @NotBlank 
    @Email 
    String email,

    String telefono
) {
    
}
