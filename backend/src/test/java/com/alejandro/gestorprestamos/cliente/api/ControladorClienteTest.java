package com.alejandro.gestorprestamos.cliente.api;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDate;

import com.alejandro.gestorprestamos.cliente.DatosDePruebaCliente;
import com.alejandro.gestorprestamos.cliente.aplicacion.*;
import com.alejandro.gestorprestamos.cliente.dominio.Cliente;
import com.alejandro.gestorprestamos.cliente.dominio.TipoDocumento;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

@Import(MapeadorClienteApi.class)
@WebMvcTest(ControladorCliente.class)
public class ControladorClienteTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CrearClienteCasoUso crearClienteCasoUso;
    @MockitoBean
    private ConsultarClientesCasoUso consultarClientesCasoUso;
    @MockitoBean
    private DarDeAltaClienteCasoUso darDeAltaClienteCasoUso;
    @MockitoBean
    private DarDeBajaClienteCasoUso darDeBajaClienteCasoUso;
    @MockitoBean
    private ActualizarClienteCasoUso actualizarClienteCasoUso;
    @MockitoBean
    private ActualizarDocumentacionClienteCasoUso actualizarDocumentacionClienteCasoUso;
    

    @Test
    void debeRechazarClienteSinNombre() throws Exception {
        String json = """
            {
                "primerApellido": "Campos",
                "fechaNacimiento": "2004-10-17",
                "tipoDocumento": "DNI",
                "numeroDocumento": "123456789A",
                "email": "pepe@gmail.com"
            }
        """;

        mockMvc.perform(
            post("/api/v1/clientes").contentType(MediaType.APPLICATION_JSON).content(json)
        ).andExpect(status().isBadRequest());

        verifyNoInteractions(crearClienteCasoUso);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "nombre",
        "primerApellido",
        "fechaNacimiento",
        "tipoDocumento",
        "numeroDocumento",
        "email"
    })
    void debeRechazarClienteSinDatosObligatorios(String campo) throws Exception {
        ObjectNode json = new ObjectMapper().createObjectNode();

        json.put("nombre", "Alejandro");
        json.put("primerApellido", "Campos");
        json.put("fechaNacimiento", "2004-10-17");
        json.put("tipoDocumento", "DNI");
        json.put("numeroDocumento", "123456789A");
        json.put("email", "pepe@gmail.com");

        json.remove(campo);

        mockMvc.perform(
            post("/api/v1/clientes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.toString())
            ).andExpect(status().isBadRequest());
        
        verifyNoInteractions(crearClienteCasoUso);
    }

    @Test
    void debeCrearClienteCorrectamente() throws Exception {
        String json = DatosDePruebaCliente.crearJsonClienteValido();

        Cliente cliente = DatosDePruebaCliente.crearClienteDominioValido();

        when(crearClienteCasoUso.ejecutar(any(CrearClienteComando.class))).thenReturn(cliente);
        
        mockMvc.perform(
            post("/api/v1/clientes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)
        ).andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").exists())
        .andExpect(jsonPath("$.nombre").value("Alejandro"))
        .andExpect(jsonPath("$.estado").value("ACTIVO"));
    }

    @Test
    void debeTransformarDtoEnComando() throws Exception {
        String json = DatosDePruebaCliente.crearJsonClienteValido();

        Cliente cliente = DatosDePruebaCliente.crearClienteDominioValido();

        when(crearClienteCasoUso.ejecutar(any(CrearClienteComando.class))).thenReturn(cliente);

        mockMvc.perform(
            post("/api/v1/clientes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)
        ).andExpect(status().isCreated());

        ArgumentCaptor<CrearClienteComando> captor = ArgumentCaptor.forClass(CrearClienteComando.class);

        verify(crearClienteCasoUso).ejecutar(captor.capture());

        CrearClienteComando comando = captor.getValue();

        assertEquals("Alejandro", comando.nombre());
        assertEquals("Campos", comando.primerApellido());
        assertEquals(LocalDate.of(2004, 10, 17), comando.fechaNacimiento());
        assertEquals(TipoDocumento.DNI, comando.tipoDocumento());
        assertEquals("123456789A", comando.numeroDocumento());
        assertEquals("pepe@gmail.com", comando.email());

    }

    
}