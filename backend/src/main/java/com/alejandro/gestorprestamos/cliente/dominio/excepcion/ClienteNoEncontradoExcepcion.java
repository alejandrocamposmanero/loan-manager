package com.alejandro.gestorprestamos.cliente.dominio.excepcion;

public class ClienteNoEncontradoExcepcion extends RuntimeException{

    public ClienteNoEncontradoExcepcion(String mensaje) {
        super(mensaje);
    }

}
