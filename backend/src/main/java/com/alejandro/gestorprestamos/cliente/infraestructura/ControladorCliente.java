package com.alejandro.gestorprestamos.cliente.infraestructura;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.alejandro.gestorprestamos.cliente.api.PeticionCrearCliente;
import com.alejandro.gestorprestamos.cliente.api.RespuestaCliente;
import com.alejandro.gestorprestamos.cliente.aplicacion.ConsultarClientesCasoUso;
import com.alejandro.gestorprestamos.cliente.aplicacion.CrearClienteCasoUso;
import com.alejandro.gestorprestamos.cliente.aplicacion.DarDeAltaClienteCasoUso;
import com.alejandro.gestorprestamos.cliente.aplicacion.DarDeBajaClienteCasoUso;
import com.alejandro.gestorprestamos.cliente.dominio.Cliente;

import jakarta.validation.Valid;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;


@RestController 
@RequestMapping("/api/v1/clientes")
public class ControladorCliente {
    
    private final CrearClienteCasoUso crearClienteCasoUso;
    private final ConsultarClientesCasoUso consultarClientesCasoUso;
    private final DarDeAltaClienteCasoUso darDeAltaClienteCasoUso;
    private final DarDeBajaClienteCasoUso darDeBajaClienteCasoUso;

    public ControladorCliente(CrearClienteCasoUso crearClienteCasoUso, ConsultarClientesCasoUso consultarClientesCasoUso, DarDeAltaClienteCasoUso darDeAltaClienteCasoUso, DarDeBajaClienteCasoUso darDeBajaClienteCasoUso) {
        this.crearClienteCasoUso = crearClienteCasoUso;
        this.consultarClientesCasoUso = consultarClientesCasoUso;
        this.darDeAltaClienteCasoUso = darDeAltaClienteCasoUso;
        this.darDeBajaClienteCasoUso = darDeBajaClienteCasoUso;
    }

    /*
     * ENDPOINTS POST
     */

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RespuestaCliente crear(@Valid @RequestBody PeticionCrearCliente peticion) {
       Cliente cliente = crearClienteCasoUso.ejecutar(peticion.nombre(), peticion.primerApellido(), peticion.segundoApellido(), peticion.tipoDocumento(), peticion.numeroDocumento(), peticion.email(), peticion.telefono());

       return new RespuestaCliente(cliente.getId(), cliente.getNombre(), cliente.getPrimerApellido(), cliente.getSegundoApellido(), cliente.getTipoDocumento(), cliente.getNumeroDocumento(), cliente.getEstado());
    }

    /*
     * ENDPOINTS GET
     */

    @GetMapping
    public List<RespuestaCliente> listar() {
        return consultarClientesCasoUso.listar().stream().map(this::aRespuesta).toList();
    }

    @GetMapping("/{id}")
    public RespuestaCliente obtener(@PathVariable UUID id) {
        return aRespuesta(consultarClientesCasoUso.buscarPorId(id));
    }

    /* 
     * ENDPOINTS PATCH
     */

    @PatchMapping("/{id}/alta")
    public RespuestaCliente darDeAlta(@PathVariable UUID id) {
        return aRespuesta(darDeAltaClienteCasoUso.ejecutar(id));
    }

    @PatchMapping("/{id}/baja")
    public RespuestaCliente darDeBaja(@PathVariable UUID id) {
        return aRespuesta(darDeBajaClienteCasoUso.ejecutar(id));
    }


    /* 
     * OTROS METODOS
     */
    
    private RespuestaCliente aRespuesta(Cliente c) {
        return new RespuestaCliente(c.getId(), c.getNombre(), c.getPrimerApellido(), c.getSegundoApellido(), c.getTipoDocumento(), c.getNumeroDocumento(), c.getEstado());
    }
}
