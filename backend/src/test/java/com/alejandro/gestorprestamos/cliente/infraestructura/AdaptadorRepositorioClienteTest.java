package com.alejandro.gestorprestamos.cliente.infraestructura;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import com.alejandro.gestorprestamos.ConfiguracionPostgresTestcontainers;
import com.alejandro.gestorprestamos.cliente.DatosDePruebaCliente;
import com.alejandro.gestorprestamos.cliente.dominio.Cliente;

import jakarta.persistence.EntityManager;

@DataJpaTest
@Import({ConfiguracionPostgresTestcontainers.class, AdaptadorRepositorioCliente.class, MapeadorClientePersistencia.class})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class AdaptadorRepositorioClienteTest {
    
    @Autowired
    private AdaptadorRepositorioCliente adaptador;
    @Autowired
    private EntityManager entityManager;

    @Test
    void debeGuardarClienteDelDominio() {
        Cliente cliente = DatosDePruebaCliente.crearClienteDominioValido();

        Cliente guardado = adaptador.guardar(cliente);

        assertNotNull(guardado.getId());

        entityManager.flush();
        entityManager.clear();

        Cliente recuperado = adaptador.buscarPorId(guardado.getId()).orElseThrow();

        assertEquals(guardado.getNombre(), recuperado.getNombre());
    }
}
