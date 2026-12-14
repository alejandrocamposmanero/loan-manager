package com.alejandro.gestorprestamos.configuracion.api;

import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.alejandro.gestorprestamos.cliente.dominio.excepcion.ClienteNoEncontradoExcepcion;
import com.alejandro.gestorprestamos.cliente.dominio.excepcion.DocumentoClienteDuplicadoExcepcion;
import com.alejandro.gestorprestamos.cliente.dominio.excepcion.EstadoNoPermitidoExcepcion;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice 
public class ManejadorGlobalExcepciones {

    private static final Logger log = LoggerFactory.getLogger(ManejadorGlobalExcepciones.class);
    
    @ExceptionHandler(ClienteNoEncontradoExcepcion.class)
    public ResponseEntity<ErrorApi> clienteNoEncontrado(ClienteNoEncontradoExcepcion ex, HttpServletRequest request) {
        return crearError(
            HttpStatus.NOT_FOUND,
            "CLIENTE_NO_ENCONTRADO",
            ex.getMessage(),
            request
        );
    }

    @ExceptionHandler(DocumentoClienteDuplicadoExcepcion.class)
    public ResponseEntity<ErrorApi> documentoDuplicado(DocumentoClienteDuplicadoExcepcion ex, HttpServletRequest request) {
        return crearError(
            HttpStatus.CONFLICT,
            "DOCUMENTO_CLIENTE_YA_EXISTE",
            ex.getMessage(),
            request
        );
    }

    @ExceptionHandler(EstadoNoPermitidoExcepcion.class)
    public ResponseEntity<ErrorApi> estadoNoPermitido(EstadoNoPermitidoExcepcion ex, HttpServletRequest request) {
        return crearError(
            HttpStatus.CONFLICT,
            "ESTADO_NO_VALIDO",
            ex.getMessage(),
            request
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorApi> manejarValidacion(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<String> detalles = ex.getBindingResult().getFieldErrors().stream()
            .map(error -> error.getField() + ": " + error.getDefaultMessage()).toList();
        @SuppressWarnings("null")
        List<String> campos = ex.getBindingResult().getFieldErrors().stream()
            .map(FieldError::getField).toList();
        log.debug("Peticion rechazada. motivo=ERROR_VALIDACION campos={}", campos);
            return crearError(
            HttpStatus.BAD_REQUEST,
            "ERROR_VALIDACION",
            "Los datos de la petición no cumplen las validaciones requeridas",
            request, 
            detalles
        );
    }

    @ExceptionHandler(DataAccessResourceFailureException.class)
    public ResponseEntity<ErrorApi> manejarErrorBaseDatos(DataAccessResourceFailureException ex, HttpServletRequest request) {
        log.error("Error de acceso a la base de datos. codigo=ERROR_BASE_DATOS");
        return crearError(
            HttpStatus.SERVICE_UNAVAILABLE,
            "ERROR_BASE_DATOS",
            "El servicio no está disponible temporalmente",
            request
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorApi> manejarIntegridad(DataIntegrityViolationException ex, HttpServletRequest request) {
        log.error("Error de integridad de datos. codigo=ERROR_INTEGRIDAD");
        return crearError(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "ERROR_INTEGRIDAD",
            "No se ha podido completar la operación",
            request
        );
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ErrorApi> manejarConcurrencia(ObjectOptimisticLockingFailureException ex, HttpServletRequest request) {
        log.warn("Operación rechazada. motivo=CONFLICTO_CONCURRENCIA");
        return crearError(
            HttpStatus.CONFLICT,
            "CONFLICTO_CONCURRENCIA",
            "El registro ha sido modificado por otro usuario",
            request
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorApi> manejarErrorGeneral(Exception ex, HttpServletRequest request) {
        log.error("Error inesperado al procesar la petición", ex);
        return crearError(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "ERROR_INTERNO",
            "Se ha producido un error interno",
            request
        );
    }

    private ResponseEntity<ErrorApi> crearError(HttpStatus estado, String codigo, String mensaje, HttpServletRequest request) {
        ErrorApi error = new ErrorApi(
            Instant.now(),
            estado.value(),
            codigo,
            mensaje,
            request.getRequestURI(),
            (String) request.getAttribute("correlationId"),
            List.of()
        );
        return ResponseEntity.status(estado).body(error);
    }

    private ResponseEntity<ErrorApi> crearError(HttpStatus estado, String codigo, String mensaje, HttpServletRequest request, List<String> detalles) {
        ErrorApi error = new ErrorApi(
            Instant.now(),
            estado.value(),
            codigo,
            mensaje,
            request.getRequestURI(),
            (String) request.getAttribute("correlationId"),
            detalles
        );
        return ResponseEntity.status(estado).body(error);
    }
}
