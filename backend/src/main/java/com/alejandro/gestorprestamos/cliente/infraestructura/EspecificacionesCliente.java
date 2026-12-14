package com.alejandro.gestorprestamos.cliente.infraestructura;

import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;

import com.alejandro.gestorprestamos.cliente.dominio.EstadoCliente;

public class EspecificacionesCliente {

    private EspecificacionesCliente() {
    }

    public static Specification<EntidadClienteJpa> nombre(String nombre) {
        return (root, query, cb) -> {
            if (nombre == null || nombre.isBlank())
                return null;
            return cb.like(cb.lower(root.get(nombre)), "%" + nombre.toLowerCase(Locale.ROOT) + "%");
        };
    }

    public static Specification<EntidadClienteJpa> estado(EstadoCliente estado) {
        return (root, query, cb) -> {
            if (estado == null)
                return null;
            return cb.equal(root.get("estado"), estado);
        };
    }
    
    public static Specification<EntidadClienteJpa> numeroDocumento(String numeroDocumento) {
        return (root, query, cb) -> {
            if (numeroDocumento == null || numeroDocumento.isBlank())
                return null;
            return cb.equal(cb.upper(root.get(numeroDocumento)), numeroDocumento.toUpperCase());
        };
    }
}
