package com.alejandro.gestorprestamos.cliente.dominio.excepcion;

public class EstadoNoPermitidoExcepcion extends RuntimeException {
    
    public EstadoNoPermitidoExcepcion(String mensaje) {
        super(mensaje);
    }
}
