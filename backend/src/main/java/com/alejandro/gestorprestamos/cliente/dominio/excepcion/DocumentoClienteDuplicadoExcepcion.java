package com.alejandro.gestorprestamos.cliente.dominio.excepcion;

public class DocumentoClienteDuplicadoExcepcion extends RuntimeException {
    
    public DocumentoClienteDuplicadoExcepcion(String mensaje) {
        super(mensaje);
    }
    
}
