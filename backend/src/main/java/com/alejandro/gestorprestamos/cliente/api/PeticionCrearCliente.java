package com.alejandro.gestorprestamos.cliente.api;

import java.time.LocalDate;

import com.alejandro.gestorprestamos.cliente.dominio.TipoDocumento;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;

public record PeticionCrearCliente(
    
    @NotBlank 
    String nombre,

    @NotBlank 
    String primerApellido,

    String segundoApellido,

    @NotNull  
    @Past 
    LocalDate fechaNacimiento,

    @NotNull  
    TipoDocumento tipoDocumento,

    @NotBlank 
    String numeroDocumento,

    @NotBlank 
    @Email 
    String email,

    String telefono
) {
    
}
