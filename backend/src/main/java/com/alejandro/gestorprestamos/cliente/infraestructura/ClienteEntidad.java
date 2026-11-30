package com.alejandro.gestorprestamos.cliente.infraestructura;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.alejandro.gestorprestamos.cliente.dominio.EstadoCliente;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity 
@Table(name = "tclientes")
public class ClienteEntidad {
    
    @Id 
    private UUID id;

    private String nombre;
    private String primerApellido;
    private String segundoApellido;
    private String tipoDocumento;
    private String numeroDocumento;
    private String email;
    private String telefono;
    
    @Enumerated(EnumType.STRING)
    private EstadoCliente estado;

    private OffsetDateTime fechaCreacion;
    private OffsetDateTime fechaActualizacion;
    
    @Version 
    private Long version;

    protected ClienteEntidad(){

    }
    
    @SuppressWarnings("java:S107")
    public ClienteEntidad(UUID id, String nombre, String primerApellido, String segundoApellido, String tipoDocumento, String numeroDocumento, String email, String telefono, EstadoCliente estado, OffsetDateTime fechaCreacion, OffsetDateTime fechaActualizacion, Long version) {
        this.id = id;
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.tipoDocumento = tipoDocumento;
        this.numeroDocumento = numeroDocumento;
        this.email = email;
        this.telefono = telefono;
        this.estado = estado;
        this.fechaCreacion = fechaCreacion;
        this.fechaActualizacion = fechaActualizacion;
        this.version = version;
    }

    public UUID getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getPrimerApellido() {
        return primerApellido;
    }

    public String getSegundoApellido() {
        return segundoApellido;
    }

    public String getTipoDocumento() {
        return tipoDocumento;
    }

    public String getNumeroDocumento() {
        return numeroDocumento;
    }

    public String getEmail() {
        return email;
    }

    public String getTelefono() {
        return telefono;
    }

    public EstadoCliente getEstado() {
        return estado;
    }

    public OffsetDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public OffsetDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public Long getVersion() {
        return version;
    }

}
