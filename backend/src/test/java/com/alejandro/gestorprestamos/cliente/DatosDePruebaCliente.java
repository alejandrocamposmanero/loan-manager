package com.alejandro.gestorprestamos.cliente;

import java.time.LocalDate;

import com.alejandro.gestorprestamos.cliente.aplicacion.CrearClienteComando;
import com.alejandro.gestorprestamos.cliente.dominio.Cliente;
import com.alejandro.gestorprestamos.cliente.dominio.TipoDocumento;

public class DatosDePruebaCliente {
 
    public static Cliente crearClienteDominioValido() {
        return new Cliente("Alejandro", 
            "Campos", 
            LocalDate.of(2004, 10, 17), 
            TipoDocumento.DNI, 
            "123456789A", 
            "pepe@gmail.com"
        );
    }

    public static String crearJsonClienteValido() {
        return """
            {
                "primerApellido": "Campos",
                "fechaNacimiento": "2004-10-17",
                "tipoDocumento": "DNI",
                "numeroDocumento": "123456789A",
                "email": "pepe@gmail.com"
            }
        """;
    }

    public static CrearClienteComando crearComandoValido() {
        return new CrearClienteComando("Alejandro", 
            "Campos", 
            "Lorente", 
            LocalDate.of(2004, 10, 17), 
            TipoDocumento.DNI, 
            "123456789A", 
            "pepe@gmail.com", 
            "123456"
        );
    }

    public static CrearClienteComando crearComandoSinDatosObligatorios() {
        return new CrearClienteComando(null, 
            "Campos", 
            "Lorente", 
            LocalDate.of(2004, 10, 17), 
            TipoDocumento.DNI, 
            "123456789A", 
            null, 
            "123456"
        );
    }

    public static CrearClienteComando crearComandoSinDatosOpcionales() {
        return new CrearClienteComando("Alejandro", 
            "Campos", 
            null, 
            LocalDate.of(2004, 10, 17), 
            TipoDocumento.DNI, 
            "123456789A", 
            "pepe@gmail.com", 
            null
        );
    }

    
}
