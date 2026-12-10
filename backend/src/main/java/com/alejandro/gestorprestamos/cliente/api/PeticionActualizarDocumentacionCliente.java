package com.alejandro.gestorprestamos.cliente.api;

import com.alejandro.gestorprestamos.cliente.dominio.TipoDocumento;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PeticionActualizarDocumentacionCliente(
   
    @NotNull 
    TipoDocumento tipoDocumento,
    
    @NotBlank 
    String numeroDocumento
) {
}
