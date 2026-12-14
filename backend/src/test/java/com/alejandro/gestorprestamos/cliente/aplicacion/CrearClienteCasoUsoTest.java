package com.alejandro.gestorprestamos.cliente.aplicacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.alejandro.gestorprestamos.cliente.DatosDePruebaCliente;
import com.alejandro.gestorprestamos.cliente.dominio.Cliente;
import com.alejandro.gestorprestamos.cliente.dominio.EstadoCliente;
import com.alejandro.gestorprestamos.cliente.dominio.RepositorioCliente;
import com.alejandro.gestorprestamos.cliente.dominio.TipoDocumento;
import com.alejandro.gestorprestamos.cliente.dominio.excepcion.DocumentoClienteDuplicadoExcepcion;

@ExtendWith(MockitoExtension.class)
public class CrearClienteCasoUsoTest {

    @Mock
    private RepositorioCliente repositorioCliente;

    @InjectMocks
    private CrearClienteCasoUso casoUso;

    

    @Test
    void debeRechazarDocumentoDuplicado() {
        CrearClienteComando datos = DatosDePruebaCliente.crearComandoValido();

        when(repositorioCliente.existeNumeroYTipoDocumento(TipoDocumento.DNI, "123456789A")).thenReturn(true);

        assertThrows(DocumentoClienteDuplicadoExcepcion.class, () -> casoUso.ejecutar(datos));

        verify(repositorioCliente, never()).guardar(any(Cliente.class));
    }
    
    @Test
    void debeCrearClienteCorrectamente() {
        CrearClienteComando datos = DatosDePruebaCliente.crearComandoValido();

        when(repositorioCliente.existeNumeroYTipoDocumento(any(TipoDocumento.class), anyString())).thenReturn(false);

        when(repositorioCliente.guardar(any(Cliente.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        Cliente resultado = casoUso.ejecutar(datos);

        assertNotNull(resultado);
        assertEquals("Alejandro", resultado.getNombre());
        assertEquals("Campos", resultado.getPrimerApellido());
        assertEquals("123456789A", resultado.getNumeroDocumento());
        assertEquals(EstadoCliente.ACTIVO, resultado.getEstado());

        verify(repositorioCliente, times(1)).guardar(any(Cliente.class));
    }

    @Test
    void debeCrearClienteActivo() {
        CrearClienteComando datos = DatosDePruebaCliente.crearComandoValido();

        when(repositorioCliente.existeNumeroYTipoDocumento(any(TipoDocumento.class), anyString())).thenReturn(false);

        when(repositorioCliente.guardar(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));

        Cliente resultado = casoUso.ejecutar(datos);

        assertNotNull(resultado);

        assertEquals(EstadoCliente.ACTIVO, resultado.getEstado());
    }

    @Test
    void debeCrearClienteSinDatosOpcionales() {
        CrearClienteComando datos = DatosDePruebaCliente.crearComandoSinDatosOpcionales();

        when(repositorioCliente.existeNumeroYTipoDocumento(any(TipoDocumento.class), anyString())).thenReturn(false);

        when(repositorioCliente.guardar(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));

        Cliente resultado = casoUso.ejecutar(datos);

        assertNotNull(resultado);

        assertNull(resultado.getSegundoApellido());
        assertNull(resultado.getTelefono());
    }

    @Test
    void debeRechazarClienteSinDatosObligatorios() {
        CrearClienteComando datos = DatosDePruebaCliente.crearComandoSinDatosObligatorios();

        when(repositorioCliente.existeNumeroYTipoDocumento(any(TipoDocumento.class), anyString())).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> casoUso.ejecutar(datos));

        verify(repositorioCliente, never()).guardar(any(Cliente.class));
    }
}
