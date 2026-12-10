package com.alejandro.gestorprestamos.cliente.aplicacion;

import java.util.UUID;

import com.alejandro.gestorprestamos.cliente.dominio.TipoDocumento;

public record ActualizarDocumentacionClienteComando(
    UUID id,
    TipoDocumento tipoDocumento,
    String numeroDocumento
) {
    
}
