package com.alejandro.gestorprestamos.cliente.infraestructura;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.alejandro.gestorprestamos.ConfiguracionPostgresTestcontainers;
import com.alejandro.gestorprestamos.cliente.dominio.EstadoCliente;
import com.alejandro.gestorprestamos.cliente.dominio.TipoDocumento;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.RollbackException;

@DataJpaTest
@Import(ConfiguracionPostgresTestcontainers.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class ClienteJpaRepositorioTest {
    
    @Autowired
    private ClienteJpaRepositorio repositorio;
    @Autowired
    private EntityManager entityManager;
    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Test
    void debeGuardarYRecuperarCliente() {
        EntidadClienteJpa cliente = crearEntidadValida();

        EntidadClienteJpa guardado = repositorio.saveAndFlush(cliente);

        UUID id = guardado.getId();

        entityManager.clear();

        EntidadClienteJpa recuperado = repositorio.findById(id).orElseThrow();

        assertEquals("Alejandro", recuperado.getNombre());
        assertEquals("123456789A", recuperado.getNumeroDocumento());
        assertEquals(EstadoCliente.ACTIVO, recuperado.getEstado());
    }

    @Test
    void debeRechazarDocumentoDuplicado() {
        EntidadClienteJpa cliente1 = crearEntidadValida();
        EntidadClienteJpa cliente2 = crearEntidadValida();

        repositorio.saveAndFlush(cliente1);
        assertThrows(DataIntegrityViolationException.class, () -> repositorio.saveAndFlush(cliente2));
    }

    @Test
    void debeActualizarVersion() {
        EntidadClienteJpa cliente = crearEntidadValida();

        EntidadClienteJpa guardado = repositorio.saveAndFlush(cliente);

        Long versionInicial = guardado.getVersion();

        guardado.setTelefono("11111111");

        repositorio.saveAndFlush(guardado);

        assertEquals(versionInicial + 1, guardado.getVersion());
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void debeRechazarVersionObsoletaYConservarCambios() {
        EntidadClienteJpa cliente = crearEntidadValida();
        
        EntidadClienteJpa guardado = repositorio.saveAndFlush(cliente);

        UUID id = guardado.getId();

        EntityManager em1 = entityManagerFactory.createEntityManager();
        EntityManager em2 = entityManagerFactory.createEntityManager();

        try {
            EntidadClienteJpa clienteA = em1.find(EntidadClienteJpa.class, id);
            EntidadClienteJpa clienteB = em2.find(EntidadClienteJpa.class, id);
            EntityTransaction transaccionA = em1.getTransaction();
            EntityTransaction transaccionB = em2.getTransaction();

            transaccionA.begin();
            clienteA.setTelefono("611111111");
            transaccionA.commit();

            transaccionB.begin();
            clienteB.setTelefono("622222222");
            RollbackException exception = assertThrows(RollbackException.class, transaccionB::commit);
            assertInstanceOf(OptimisticLockException.class, exception.getCause());
        } finally {
            if (em1.getTransaction().isActive())
                em2.getTransaction().rollback();

            if (em2.getTransaction().isActive())
                em2.getTransaction().rollback();
        }

        EntityManager emVerification = entityManagerFactory.createEntityManager();

        try {
            EntidadClienteJpa resultado = emVerification.find(EntidadClienteJpa.class, id);

            assertEquals("611111111", resultado.getTelefono());
            assertEquals(1L, resultado.getVersion());
        } finally {
            emVerification.close();
            repositorio.deleteById(id);
        }
    }

    @Test
    void debeEstablecerFechasAlCrearCliente() {
        EntidadClienteJpa cliente = crearEntidadValida();

        EntidadClienteJpa guardado = repositorio.saveAndFlush(cliente);

        assertNotNull(guardado.getFechaCreacion());
        assertNotNull(guardado.getFechaActualizacion());

        assertEquals(guardado.getFechaCreacion(), guardado.getFechaActualizacion());
    }

    @Test
    void debeActualizarFechasAlActualizarCliente() {
        EntidadClienteJpa cliente = crearEntidadValida();

        EntidadClienteJpa guardado = repositorio.saveAndFlush(cliente);

        OffsetDateTime fechaActualizacion = guardado.getFechaActualizacion();

        guardado.setTelefono("611111111");
        repositorio.saveAndFlush(guardado);
        
        assertNotEquals(fechaActualizacion, guardado.getFechaActualizacion());
    }

    private EntidadClienteJpa crearEntidadValida() {
        EntidadClienteJpa entidad = new EntidadClienteJpa();

        entidad.setId(UUID.randomUUID());
        entidad.setNombre("Alejandro");
        entidad.setPrimerApellido("Campos");
        entidad.setSegundoApellido("Lorente");
        entidad.setFechaNacimiento(LocalDate.of(2004, 10, 17));
        entidad.setTipoDocumento(TipoDocumento.DNI);
        entidad.setNumeroDocumento("123456789A");
        entidad.setEmail("pepe@gmail.com");
        entidad.setTelefono("12345678");
        entidad.setEstado(EstadoCliente.ACTIVO);
        entidad.setFechaCreacion(OffsetDateTime.now());
        entidad.setFechaActualizacion(OffsetDateTime.now());

        return entidad;
    }
}
