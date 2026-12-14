package com.alejandro.gestorprestamos.cliente.api;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.alejandro.gestorprestamos.cliente.aplicacion.ActualizarClienteCasoUso;
import com.alejandro.gestorprestamos.cliente.aplicacion.ActualizarClienteComando;
import com.alejandro.gestorprestamos.cliente.aplicacion.ActualizarDocumentacionClienteCasoUso;
import com.alejandro.gestorprestamos.cliente.aplicacion.ActualizarDocumentacionClienteComando;
import com.alejandro.gestorprestamos.cliente.aplicacion.ConsultarClientesCasoUso;
import com.alejandro.gestorprestamos.cliente.aplicacion.CrearClienteCasoUso;
import com.alejandro.gestorprestamos.cliente.aplicacion.CrearClienteComando;
import com.alejandro.gestorprestamos.cliente.aplicacion.DarDeAltaClienteCasoUso;
import com.alejandro.gestorprestamos.cliente.aplicacion.DarDeBajaClienteCasoUso;
import com.alejandro.gestorprestamos.cliente.dominio.Cliente;
import com.alejandro.gestorprestamos.cliente.dominio.EstadoCliente;
import com.alejandro.gestorprestamos.cliente.dominio.FiltroCliente;

import jakarta.validation.Valid;

import java.net.URI;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;



@RestController 
@RequestMapping("/api/v1/clientes")
public class ControladorCliente {
    
    private final CrearClienteCasoUso crearClienteCasoUso;
    private final ConsultarClientesCasoUso consultarClientesCasoUso;
    private final DarDeAltaClienteCasoUso darDeAltaClienteCasoUso;
    private final DarDeBajaClienteCasoUso darDeBajaClienteCasoUso;
    private final ActualizarClienteCasoUso actualizarClienteCasoUso;
    private final ActualizarDocumentacionClienteCasoUso actualizarDocumentacionClienteCasoUso;
    private final MapeadorClienteApi mapper;

    public ControladorCliente(
        CrearClienteCasoUso crearClienteCasoUso,
        ConsultarClientesCasoUso consultarClientesCasoUso, 
        DarDeAltaClienteCasoUso darDeAltaClienteCasoUso, 
        DarDeBajaClienteCasoUso darDeBajaClienteCasoUso, 
        ActualizarClienteCasoUso actualizarClienteCasoUso, 
        ActualizarDocumentacionClienteCasoUso actualizarDocumentacionClienteCasoUso,
        MapeadorClienteApi mapper
    ) {

        this.crearClienteCasoUso = crearClienteCasoUso;
        this.consultarClientesCasoUso = consultarClientesCasoUso;
        this.darDeAltaClienteCasoUso = darDeAltaClienteCasoUso;
        this.darDeBajaClienteCasoUso = darDeBajaClienteCasoUso;
        this.actualizarClienteCasoUso = actualizarClienteCasoUso;
        this.actualizarDocumentacionClienteCasoUso = actualizarDocumentacionClienteCasoUso;
        this.mapper = mapper;
    }

    /*
     * ENDPOINTS POST
     */

    @PostMapping
    public ResponseEntity<RespuestaCliente> crear(@Valid @RequestBody PeticionCrearCliente peticion) {
        CrearClienteComando comando = mapper.aComandoCrear(peticion);
        Cliente cliente = crearClienteCasoUso.ejecutar(comando);
        RespuestaCliente respuesta = mapper.aRespuesta(cliente);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").
            buildAndExpand(cliente.getId()).toUri();
        return ResponseEntity.created(location).body(respuesta);
    }

    /*
     * ENDPOINTS GET
     */

    @GetMapping
    public ResponseEntity<PagedModel<RespuestaCliente>> listar(
        @RequestParam(required = false) String numeroDocumento, 
        @RequestParam(required = false) String nombre,
        @RequestParam(required = false) EstadoCliente estado,
        @PageableDefault(size = 20, sort = "nombre", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        FiltroCliente filtros = new FiltroCliente(nombre, estado, numeroDocumento);
        Page<RespuestaCliente> clientes = consultarClientesCasoUso.listar(filtros, pageable).map(mapper::aRespuesta);
        return ResponseEntity.ok(new PagedModel<>(clientes));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RespuestaCliente> obtener(@PathVariable UUID id) {
        Cliente cliente = consultarClientesCasoUso.buscarPorId(id);
        RespuestaCliente respuesta = mapper.aRespuesta(cliente);
        return ResponseEntity.ok(respuesta);
    }

    /* 
     * ENDPOINTS PUT
     */

    @PutMapping("/{id}")
    public ResponseEntity<RespuestaCliente> actualizar(@PathVariable UUID id, @Valid @RequestBody PeticionActualizarCliente peticion) {
        ActualizarClienteComando comando = mapper.aComandoActualizar(id, peticion);
        Cliente cliente = actualizarClienteCasoUso.ejecutar(comando);
        RespuestaCliente respuesta = mapper.aRespuesta(cliente);
        return ResponseEntity.ok(respuesta);
    }

    @PatchMapping("/{id}/documentacion")
    public ResponseEntity<RespuestaCliente> modificarDocumentoIdentidad(@PathVariable UUID id, @Valid @RequestBody PeticionActualizarDocumentacionCliente peticion) {
        ActualizarDocumentacionClienteComando comando = mapper.aComandoActualizarDocumentacion(id, peticion);
        Cliente cliente = actualizarDocumentacionClienteCasoUso.ejecutar(comando);
        RespuestaCliente respuesta = mapper.aRespuesta(cliente);
        return ResponseEntity.ok(respuesta);
    }

    /* 
     * ENDPOINTS PATCH
     */

    @PatchMapping("/{id}/alta")
    public ResponseEntity<RespuestaCliente> darDeAlta(@PathVariable UUID id) {
        Cliente cliente = darDeAltaClienteCasoUso.ejecutar(id);
        RespuestaCliente respuesta = mapper.aRespuesta(cliente);
        return ResponseEntity.ok(respuesta);
    }

    @PatchMapping("/{id}/baja")
    public ResponseEntity<RespuestaCliente> darDeBaja(@PathVariable UUID id) {
        Cliente cliente = darDeBajaClienteCasoUso.ejecutar(id);
        RespuestaCliente respuesta = mapper.aRespuesta(cliente);
        return ResponseEntity.ok(respuesta);
    }
    
    
}
