package com.alejandro.gestorprestamos.cliente.dominio;

public record FiltroCliente(
    String nombre,
    EstadoCliente estado,
    String numeroDocumento
) {
    
}
