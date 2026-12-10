package com.alejandro.gestorprestamos.cliente.dominio;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.UUID;

public class Cliente {
    
    private final UUID id;
    private String nombre;
    private String primerApellido;
    private String segundoApellido;
    private LocalDate fechaNacimiento;
    private TipoDocumento tipoDocumento;
    private String numeroDocumento;
    private String email;
    private String telefono;
    private EstadoCliente estado;
    private final OffsetDateTime fechaCreacion;
    private OffsetDateTime fechaActualizacion;
    private Long version;

    private Cliente () {
        this.id = UUID.randomUUID();
        this.fechaCreacion = OffsetDateTime.now(ZoneId.of("Europe/Madrid"));
        this.estado = EstadoCliente.ACTIVO;
        actualizarFecha();

    }

    public Cliente(String nombre, String primerApellido, LocalDate fechaNacimiento, TipoDocumento tipoDocumento, String numeroDocumento, String email) {
        this();
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.fechaNacimiento = fechaNacimiento;
        this.tipoDocumento = tipoDocumento;
        this.numeroDocumento = numeroDocumento;
        this.email = email;
    }
    
    @SuppressWarnings("java:S107")
    public Cliente(String nombre, String primerApellido, String segundoApellido, LocalDate fechaNacimiento, TipoDocumento tipoDocumento, String numeroDocumento, String email, String telefono) {
        this(nombre, primerApellido, fechaNacimiento, tipoDocumento, numeroDocumento, email);
        this.segundoApellido = segundoApellido;
        this.telefono = telefono;
    }

    @SuppressWarnings("java:S107")
    private Cliente(UUID id, String nombre, String primerApellido, String segundoApellido, LocalDate fechaNacimiento, TipoDocumento tipoDocumento, String numeroDocumento, String email, String telefono, EstadoCliente estado, OffsetDateTime fechaCreacion, OffsetDateTime fechaActualizacion, Long version) {
        this.id = id;
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.fechaNacimiento = fechaNacimiento;
        this.tipoDocumento = tipoDocumento;
        this.numeroDocumento = numeroDocumento;
        this.email = email;
        this.telefono = telefono;
        this.estado = estado;
        this.fechaCreacion = fechaCreacion;
        this.fechaActualizacion = fechaActualizacion;
        this.version = version;
    }

    @SuppressWarnings("java:S107")
    public static Cliente reconstruir(UUID id, String nombre, String primerApellido, String segundoApellido, LocalDate fechaNacimiento, TipoDocumento tipoDocumento, String numeroDocumento, String email, String telefono, EstadoCliente estado, OffsetDateTime fechaCreacion, OffsetDateTime fechaActualizacion, Long version) {
        return new Cliente(
            id, 
            nombre, 
            primerApellido, 
            segundoApellido, 
            fechaNacimiento, 
            tipoDocumento, 
            numeroDocumento, 
            email, 
            telefono, 
            estado, 
            fechaCreacion, 
            fechaActualizacion, 
            version);
    }

    public void darDeAlta(){
        if (this.estado == EstadoCliente.ACTIVO) 
            throw new IllegalStateException("No se puede dar de alta a un cliente que ya está dado de alta");
        this.estado = EstadoCliente.ACTIVO;
        actualizarFecha();
    }

    public void darDeBaja() {
        if (this.estado == EstadoCliente.INACTIVO)
            throw new IllegalStateException("El cliente ya ha sido dado de baja");
        this.estado = EstadoCliente.INACTIVO;
        actualizarFecha();
    }

    public boolean estaActivo() {
        return this.estado == EstadoCliente.ACTIVO;
    }

    private void actualizarFecha() {
        this.fechaActualizacion = OffsetDateTime.now(ZoneId.of("Europe/Madrid"));
    }

    public void modificarDatos(String nombre, String primerApellido, String segundoApellido, String email, String telefono) {
        if(segundoApellido == null)
            segundoApellido = this.segundoApellido;
        
        if(telefono == null)
            telefono = this.telefono;

        modificarNombreYApellidos(nombre, primerApellido, segundoApellido);
        modificarDatosContacto(email, telefono);
        actualizarFecha();
    }

    public void modificarNombreYApellidos(String nombre, String primerApellido, String segundoApellido) {
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        actualizarFecha();
    }

    public void modificarDatosContacto(String email, String telefono) {
        this.telefono = telefono;
        this.email = email;
        actualizarFecha();
    }

    public void modificarDocumentacion(TipoDocumento tipoDocumento, String numeroDocumento) {
        this.tipoDocumento = tipoDocumento;
        this.numeroDocumento = numeroDocumento;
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

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public TipoDocumento getTipoDocumento() {
        return tipoDocumento;
    }

    public String getNumeroDocumento() {
        return numeroDocumento;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getEmail() {
        return email;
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
