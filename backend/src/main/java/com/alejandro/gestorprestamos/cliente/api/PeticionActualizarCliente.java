package com.alejandro.gestorprestamos.cliente.api;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record PeticionActualizarCliente(
    
    @NotBlank 
    String nombre,
    
    @NotBlank
    String primerApellido,

    String segundoApellido,
    
    @NotBlank 
    @Email 
    String email,
    
    String telefono
) {
    
}
