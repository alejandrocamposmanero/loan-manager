Alejandro, para empezar a implementar tests en **LoanManager**, te recomiendo aprenderlos directamente sobre las funcionalidades que ya has diseñado, en lugar de hacer ejercicios genéricos que después no sepas trasladar a tu aplicación.

Como nunca has desarrollado tests, vamos a partir de cero: **qué es un test, qué dependencias necesitas, cómo se escribe, qué tipos existen y cómo aplicarlos a tu arquitectura de Spring Boot**.

Voy a utilizar como referencia tu arquitectura modular en español, con Java 21, Spring Boot 3, Maven, JPA y PostgreSQL, y los requisitos funcionales de clientes, préstamos, seguridad y auditoría.

# 1. ¿Qué es realmente un test?

Un test es un pequeño programa que comprueba automáticamente que otro fragmento de código funciona como esperamos.

Imagina que tienes una función que calcula el capital pendiente de un préstamo.

```java
public BigDecimal calcularCapitalPendiente(
        BigDecimal capitalInicial,
        BigDecimal capitalAmortizado) {

    return capitalInicial.subtract(capitalAmortizado);
}
```

Quieres comprobar que:

- Capital inicial: 10.000 €
- Capital amortizado: 2.000 €
- Resultado esperado: 8.000 €

Podrías ejecutar la aplicación, introducir esos datos y comprobar manualmente el resultado.

Pero ¿qué ocurre si modificas la función dentro de tres meses?

Tendrías que repetir la comprobación.

**Un test automatiza esa verificación y te permite ejecutarla tantas veces como quieras.**

Por ejemplo:

```java
@Test
void debeCalcularCapitalPendiente() {

    BigDecimal resultado = calculadora.calcularCapitalPendiente(
        new BigDecimal("10000"),
        new BigDecimal("2000")
    );

    assertEquals(new BigDecimal("8000"), resultado);
}
```

La anotación `@Test` indica que ese método es una prueba.

`assertEquals()` comprueba que el resultado obtenido coincide con el esperado.

Si coincide, el test pasa.

Si no coincide, falla.

Y lo importante es que **no necesitas arrancar manualmente la aplicación para ejecutar este test**.

# 2. ¿Qué tipos de tests necesitas?

Para LoanManager, distinguiría estos tipos:

| Tipo | Qué comprueba | Herramientas | Prioridad |
|---|---|---|---|
| Unitario | Una clase o regla de negocio aislada | JUnit 5 | Muy alta |
| Unitario con mocks | Un caso de uso sin acceder a dependencias reales | JUnit 5 + Mockito | Muy alta |
| Controlador/API | Peticiones, validaciones y respuestas HTTP | MockMvc | Alta |
| Integración | Funcionamiento con PostgreSQL real | Spring Boot Test + Testcontainers | Muy alta |
| Seguridad | Autenticación y permisos | Spring Security Test | Alta |
| Contrato | Compatibilidad de la API con OpenAPI | OpenAPI + validadores | Media |
| End-to-end (E2E) | Un proceso funcional completo | Spring Boot Test / Playwright | Media |

Esta clasificación encaja con la estrategia de testing definida en [Requisitos Aplicación.page](https://m365.cloud.microsoft/chat/pages/eyJ1IjoiaHR0cHM6Ly9zcG8tZ2xvYmFsLmtwbWcuY29tL2NvbnRlbnRzdG9yYWdlL3g4Rk5PLXh0c2t1Q1JYMl9mTVRITFFIb18wMlhoaXBBbldPUjR6OUJGdzA%5FbmF2PWN6MGxNa1pqYjI1MFpXNTBjM1J2Y21GblpTVXlSbmc0Ums1UEpUSkVlSFJ6YTNWRFVsZ3lKVFZHWmsxVVNFeFJTRzhsTlVZd01saG9hWEJCYmxkUFVqUjZPVUpHZHpBbVpEMWlKVEl4TjBVeGNXbFRiRTh6VldsRE1sUm5jRTU0T1RGdmJqTm9KVFZHVjJWQmNIQndRMjR4YlZJeE9YZENZMnN5TjNST1RWUTRUMnR1VVhGRk1VOUpUMnd3U0ZKTEptWTlNREUwVUZaWE0xaEZTalpWUXpOWVdGcFNXazVDTWxOT1ZraFBTRTVGV2xnMFZpWmpQU1V5UmcifQ?auth=2&EntityRepresentationId=d1195e38-4dc5-45ab-b184-6f4bd166b7f7) y [Arquitectura Inicial.page](https://m365.cloud.microsoft/chat/pages/eyJ1IjoiaHR0cHM6Ly9zcG8tZ2xvYmFsLmtwbWcuY29tL2NvbnRlbnRzdG9yYWdlL3g4Rk5PLXh0c2t1Q1JYMl9mTVRITFFIb18wMlhoaXBBbldPUjR6OUJGdzA%5FbmF2PWN6MGxNa1pqYjI1MFpXNTBjM1J2Y21GblpTVXlSbmc0Ums1UEpUSkVlSFJ6YTNWRFVsZ3lKVFZHWmsxVVNFeFJTRzhsTlVZd01saG9hWEJCYmxkUFVqUjZPVUpHZHpBbVpEMWlKVEl4TjBVeGNXbFRiRTh6VldsRE1sUm5jRTU0T1RGdmJqTm9KVFZHVjJWQmNIQndRMjR4YlZJeE9YZENZMnN5TjNST1RWUTRUMnR1VVhGRk1VOUpUMnd3U0ZKTEptWTlNREUwVUZaWE0xaEVTRlJHVjFnM1RGcFVTa3BHVEVKUVJVWXpOMHBOVURWTldpWmpQU1V5UmcifQ?auth=2&EntityRepresentationId=63e9d0b6-25f8-40c0-a282-f28ec03ec05d).

**Mi recomendación:** empieza por los unitarios y los tests de casos de uso. Después incorpora controladores e integración. Deja E2E y contratos para cuando tengas más funcionalidades desarrolladas.

# 3. Dependencias necesarias

En tu proyecto Maven, abre:

`backend/pom.xml`

## 3.1. Dependencia principal

Si utilizas Spring Boot 3, añade:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>
```

Esta dependencia incluye herramientas fundamentales:

- **JUnit Jupiter:** ejecutar tests.
- **Mockito:** simular dependencias.
- **AssertJ:** realizar comprobaciones expresivas.
- **Spring Test:** probar componentes de Spring.
- **MockMvc:** probar endpoints HTTP sin levantar un servidor real.

Es posible que ya la tengas instalada.

## 3.2. Testcontainers

Para realizar pruebas contra PostgreSQL real:

```xml
<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>junit-jupiter</artifactId>
    <scope>test</scope>
</dependency>

<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>postgresql</artifactId>
    <scope>test</scope>
</dependency>
```

Spring Boot puede gestionar las versiones compatibles mediante su BOM. Si tu proyecto no las gestiona, necesitarás configurar el BOM correspondiente.

Además, recomiendo:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-testcontainers</artifactId>
    <scope>test</scope>
</dependency>
```

Esta última facilita la integración entre Spring Boot y Testcontainers.

**Necesitarás Docker funcionando** para ejecutar los tests con contenedores.

## 3.3. Spring Security Test

Cuando pruebes los permisos:

```xml
<dependency>
    <groupId>org.springframework.security</groupId>
    <artifactId>spring-security-test</artifactId>
    <scope>test</scope>
</dependency>
```

## Resumen

Para empezar ahora mismo:

**Imprescindible:**

- `spring-boot-starter-test`

**Cuando pruebes PostgreSQL:**

- `spring-boot-testcontainers`
- `testcontainers-junit-jupiter`
- `testcontainers-postgresql`

**Cuando pruebes seguridad:**

- `spring-security-test`

No necesitas instalar JUnit y Mockito por separado si ya utilizas el starter de testing.

# 4. ¿Dónde se escriben los tests?

Maven distingue dos carpetas:

```text
backend/
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/alejandro/gestorprestamos/
│   │           ├── cliente/
│   │           ├── prestamo/
│   │           └── seguridad/
│   │
│   └── test/
│       └── java/
│           └── com/alejandro/gestorprestamos/
│               ├── cliente/
│               ├── prestamo/
│               └── seguridad/
│
└── pom.xml
```

- `src/main/java`: código de la aplicación.
- `src/test/java`: código de las pruebas.

Normalmente, mantendrás en `test` una estructura de paquetes equivalente a la de `main`.

Por ejemplo:

**Clase real:**

`cliente/aplicacion/CrearClienteCasoUso.java`

**Clase de pruebas:**

`cliente/aplicacion/CrearClienteCasoUsoTest.java`

Ahora vamos a ver ejemplos concretos.

# 5. Test unitario: comprobar una regla de negocio

Este es el primer tipo que aprendería.

No necesita:

- Spring Boot arrancado.
- PostgreSQL.
- Docker.
- Mockito.

Solo Java y JUnit.

### Ejemplo: calcular capital pendiente

Supongamos esta clase:

```java
public class CalculadoraCapital {

    public BigDecimal calcularPendiente(
            BigDecimal capitalInicial,
            BigDecimal capitalAmortizado) {

        if (capitalAmortizado.compareTo(capitalInicial) > 0) {
            throw new IllegalArgumentException(
                "El capital amortizado no puede superar al inicial"
            );
        }

        return capitalInicial.subtract(capitalAmortizado);
    }
}
```

Creamos:

`CalculadoraCapitalTest.java`

```java
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class CalculadoraCapitalTest {

    private final CalculadoraCapital calculadora =
            new CalculadoraCapital();

    @Test
    void debeCalcularCapitalPendienteCorrectamente() {

        // ARRANGE: preparar los datos
        BigDecimal inicial = new BigDecimal("10000");
        BigDecimal amortizado = new BigDecimal("2000");

        // ACT: ejecutar el método
        BigDecimal resultado =
                calculadora.calcularPendiente(inicial, amortizado);

        // ASSERT: comprobar el resultado
        assertEquals(
            new BigDecimal("8000"),
            resultado
        );
    }

    @Test
    void debeRechazarAmortizacionSuperiorAlCapital() {

        BigDecimal inicial = new BigDecimal("1000");
        BigDecimal amortizado = new BigDecimal("1500");

        assertThrows(
            IllegalArgumentException.class,
            () -> calculadora.calcularPendiente(
                inicial,
                amortizado
            )
        );
    }
}
```

### ¿Qué debes aprender aquí?

La estructura **AAA**:

1. **Arrange:** preparas los datos.
2. **Act:** ejecutas el método.
3. **Assert:** compruebas el resultado.

También has utilizado dos comprobaciones:

- `assertEquals()`: verifica un resultado.
- `assertThrows()`: verifica que se produce una excepción.

Para LoanManager, utilizarás muchísimo ambas.

En cálculos monetarios, recuerda que `BigDecimal.equals()` también compara la escala. Si quieres comprobar igualdad numérica entre `8000` y `8000.00`, puedes utilizar `compareTo()` o una aserción adecuada.

# 6. Test unitario con Mockito: probar un caso de uso

Aquí empieza una parte muy importante para tu arquitectura.

Imagina este caso de uso:

`CrearClienteCasoUso`

Su responsabilidad es:

1. Comprobar si existe el documento.
2. Rechazar duplicados.
3. Crear el cliente.
4. Guardarlo.

Pero tiene una dependencia:

`RepositorioCliente`

**¿Cómo pruebas el caso de uso sin necesitar PostgreSQL?**

Utilizando Mockito.

## 6.1. ¿Qué es un mock?

Un mock es un objeto simulado que sustituye a una dependencia real.

Por ejemplo:

Tu caso de uso llama a:

```java
repositorio.existePorDocumento("12345678Z");
```

Normalmente, eso podría acabar consultando PostgreSQL.

Con Mockito puedes decirle:

Cuando alguien consulte este documento, responde `false`.

Sin acceder realmente a la base de datos.

## 6.2. Ejemplo

Supongamos que tu caso de uso tiene este constructor:

```java
public CrearClienteCasoUso(RepositorioCliente repositorio) {
    this.repositorio = repositorio;
}
```

Y un método:

```java
Cliente ejecutar(DatosCrearCliente datos);
```

Creamos el test:

```java
@ExtendWith(MockitoExtension.class)
class CrearClienteCasoUsoTest {

    @Mock
    private RepositorioCliente repositorio;

    @InjectMocks
    private CrearClienteCasoUso casoUso;

    @Test
    void debeRechazarDocumentoDuplicado() {

        // ARRANGE
        DatosCrearCliente datos = new DatosCrearCliente(
            "Juan",
            "García",
            "DNI",
            "12345678Z"
        );

        when(repositorio.existePorDocumento("12345678Z"))
            .thenReturn(true);

        // ACT + ASSERT
        assertThrows(
            DocumentoClienteDuplicadoExcepcion.class,
            () -> casoUso.ejecutar(datos)
        );

        verify(repositorio, never())
            .guardar(any(Cliente.class));
    }
}
```

Este ejemplo es una plantilla: `DatosCrearCliente`, la excepción y las firmas deben adaptarse a las clases reales que hayas implementado.

### ¿Qué significa cada anotación?

`@Mock`

Crea un repositorio simulado.

`@InjectMocks`

Construye el caso de uso e intenta inyectarle sus dependencias simuladas.

`when().thenReturn()`

Configura el comportamiento del mock.

`verify()`

Comprueba que se llamó o no se llamó a un método.

En nuestro ejemplo verificamos que **no se ha guardado ningún cliente** cuando el documento está duplicado.

Esto es importante: no solo comprobamos que se lanza una excepción, también que la operación no produce efectos incorrectos.

# 7. Test de controlador: comprobar una API REST

Ahora queremos probar la capa HTTP.

Por ejemplo:

`POST /api/v1/clientes`

Tu documentación establece que:

- Un cliente válido debe devolver HTTP 201.
- Una petición con campos obligatorios vacíos debe devolver HTTP 400.
- Un documento duplicado debe devolver HTTP 409.

Para probarlo utilizaremos **MockMvc**.

## Ejemplo: petición inválida

Suponiendo que `ControladorCliente` utiliza `@Valid` sobre el DTO:

```java
@WebMvcTest(ControladorCliente.class)
class ControladorClienteTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CrearClienteCasoUso crearClienteCasoUso;

    @Test
    void debeRechazarClienteSinNombre() throws Exception {

        String json = """
            {
                "nombre": "",
                "apellidos": "García",
                "tipoDocumento": "DNI",
                "numeroDocumento": "12345678Z",
                "email": "juan@example.com"
            }
            """;

        mockMvc.perform(
                post("/api/v1/clientes")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json)
            )
            .andExpect(status().isBadRequest());
    }
}
```

`@MockitoBean` corresponde a versiones recientes de Spring Boot 3. En versiones anteriores puedes encontrar `@MockBean`.

### ¿Qué estamos comprobando?

MockMvc simula una petición HTTP.

El test envía un JSON inválido.

Spring MVC ejecuta las validaciones.

Y comprobamos que devuelve:

`400 Bad Request`

**Importante:** este ejemplo presupone que el DTO tiene `@NotBlank` y que el controlador utiliza `@Valid`.

Si ya has incorporado Spring Security, también tendrás que configurar un usuario de prueba autorizado o importar la configuración de seguridad correspondiente.

# 8. Test de integración: comprobar PostgreSQL real

Hasta ahora hemos probado código aislado y comportamiento HTTP.

Pero todavía queda una pregunta:

**¿Realmente funciona la persistencia de datos?**

Para comprobarlo utilizaremos Testcontainers.

Esta herramienta permite arrancar temporalmente una instancia real de PostgreSQL dentro de Docker.

Así puedes comprobar:

- Entidades JPA.
- Consultas.
- Restricciones UNIQUE.
- Relaciones.
- Migraciones Flyway.
- Comportamiento real de PostgreSQL.

## Ejemplo: impedir documentos duplicados

```java
@Testcontainers
@DataJpaTest
@Import(TestcontainersConfiguration.class)
class RepositorioClienteJpaTest {

    @Autowired
    private RepositorioClienteJpa repositorio;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void debeRechazarDocumentoDuplicado() {

        EntidadClienteJpa cliente1 =
            crearCliente("12345678Z");

        EntidadClienteJpa cliente2 =
            crearCliente("12345678Z");

        repositorio.saveAndFlush(cliente1);

        assertThrows(
            DataIntegrityViolationException.class,
            () -> repositorio.saveAndFlush(cliente2)
        );
    }
}
```

En este ejemplo, `crearCliente()` es un método auxiliar que debes implementar para construir entidades válidas con UUID y todos sus campos obligatorios.

También necesitarás una configuración de Testcontainers que proporcione PostgreSQL al contexto de Spring.

Por ejemplo:

```java
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    PostgreSQLContainer<?> postgresContainer() {
        return new PostgreSQLContainer<>("postgres:16");
    }
}
```

Con `@ServiceConnection`, Spring Boot puede configurar automáticamente la conexión a ese contenedor.

En este caso, `@Testcontainers` no es imprescindible porque Spring administra el contenedor declarado como bean.

**Atención a dos detalles:**

1. Para probar PostgreSQL real, evita que `@DataJpaTest` sustituya tu conexión por una base de datos embebida. Puedes añadir `@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)`.
2. Si quieres comprobar Flyway, configura el test para ejecutar las migraciones reales y valida que el esquema resultante coincide con tus entidades.

Este test es especialmente importante porque el documento único es una regla funcional y también una restricción de integridad de tu base de datos.

# 9. Test de seguridad: comprobar permisos

Cuando implementes Spring Security, necesitarás verificar que los roles funcionan correctamente.

En LoanManager has definido:

- ADMIN: administración y operaciones.
- GESTOR: operaciones bancarias.
- CONSULTA: acceso de lectura.

Por ejemplo, CONSULTA no puede crear clientes.

## Ejemplo con Spring Security Test

```java
@WebMvcTest(ControladorCliente.class)
@Import(ConfiguracionSeguridad.class)
class SeguridadClienteTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CrearClienteCasoUso crearClienteCasoUso;

    @Test
    @WithMockUser(roles = "CONSULTA")
    void usuarioConsultaNoPuedeCrearClientes() throws Exception {

        String json = """
            {
                "nombre": "Juan",
                "apellidos": "García",
                "tipoDocumento": "DNI",
                "numeroDocumento": "12345678Z"
            }
            """;

        mockMvc.perform(
                post("/api/v1/clientes")
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json)
            )
            .andExpect(status().isForbidden());
    }
}
```

Este test presupone que `ConfiguracionSeguridad` permite cargar un contexto de prueba completo y que la operación está protegida para GESTOR y ADMIN.

### ¿Qué hace `@WithMockUser`?

Simula un usuario autenticado.

No necesitas iniciar sesión realmente.

```java
@WithMockUser(roles = "CONSULTA")
```

Significa:

Ejecuta este test como si la petición la realizara un usuario con rol CONSULTA.

La llamada `.with(csrf())` añade un token CSRF válido para que, cuando esa protección esté habilitada, el test compruebe los permisos y no falle antes por ausencia del token.

Más adelante deberás añadir pruebas con JWT reales, tokens expirados y credenciales inválidas.

# 10. Test de contrato: comprobar que tu API mantiene lo acordado

Imagina que React espera esta respuesta:

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "nombre": "Juan",
  "estado": "ACTIVO"
}
```

Pero modificas el backend y empiezas a devolver:

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "nombreCompleto": "Juan García",
  "estadoCliente": "ACTIVO"
}
```

El backend puede seguir funcionando perfectamente.

Sin embargo, el frontend podría dejar de funcionar porque esperaba otros nombres de campos.

Los tests de contrato sirven para detectar este tipo de incompatibilidades.

### Ejemplo básico

Puedes empezar comprobando la estructura de una respuesta:

```java
mockMvc.perform(
        get("/api/v1/clientes/{id}", clienteId)
    )
    .andExpect(status().isOk())
    .andExpect(jsonPath("$.id").exists())
    .andExpect(jsonPath("$.nombre").exists())
    .andExpect(jsonPath("$.estado").value("ACTIVO"));
```

Este es un primer ejercicio de compatibilidad de respuesta, **no una validación completa del contrato OpenAPI**.

Cuando tengas el contrato formalizado, incorpora un validador OpenAPI o pruebas de contrato entre consumidor y proveedor.

# 11. Test end-to-end: comprobar un proceso completo

Este es el test que más se parece a utilizar realmente LoanManager.

En tu documentación has definido el siguiente recorrido:

1. Crear cliente.
2. Crear solicitud de préstamo.
3. Enviar a aprobación.
4. Aprobar.
5. Formalizar.
6. Activar.
7. Generar cuotas.
8. Registrar pago.
9. Consultar capital pendiente.

Un test E2E ejecutaría ese recorrido completo.

## Ejemplo conceptual en Java

```java
@Test
void debeCompletarCicloBasicoPrestamo() {

    // 1. Crear cliente
    UUID clienteId = crearCliente();

    // 2. Crear solicitud
    UUID prestamoId = crearPrestamo(
        clienteId,
        new BigDecimal("10000")
    );

    // 3. Enviar a aprobación
    enviarAprobacion(prestamoId);

    // 4. Aprobar
    aprobarPrestamo(prestamoId);

    // 5. Formalizar
    formalizarPrestamo(prestamoId);

    // 6. Activar
    activarPrestamo(prestamoId);

    // 7. Consultar cuotas
    List<Cuota> cuotas = consultarCuotas(prestamoId);

    assertEquals(36, cuotas.size());

    // 8. Registrar pago
    registrarPago(prestamoId, cuotas.get(0));

    // 9. Comprobar saldo
    BigDecimal capitalPendiente =
        consultarCapitalPendiente(prestamoId);

    assertTrue(
        capitalPendiente.compareTo(
            new BigDecimal("10000")
        ) < 0
    );
}
```

Los métodos auxiliares son ilustrativos: debes implementarlos para que realicen peticiones HTTP reales contra la aplicación de pruebas.

Para convertirlo en una prueba E2E de backend puedes utilizar:

- `@SpringBootTest(webEnvironment = RANDOM_PORT)`
- Un cliente HTTP de pruebas.
- Testcontainers con PostgreSQL.
- Datos iniciales controlados.

Si posteriormente quieres probar también el navegador React, utilizaría Playwright.

# 12. ¿Cómo ejecutar los tests?

Desde IntelliJ IDEA puedes abrir una clase de test y pulsar el botón de ejecución junto al método.

También puedes ejecutarlos desde Maven.

Para todos los tests unitarios:

```bash
mvn test
```

Para una clase concreta:

```bash
mvn -Dtest=CalculadoraCapitalTest test
```

Para un método:

```bash
mvn -Dtest=CalculadoraCapitalTest#debeCalcularCapitalPendienteCorrectamente test
```

Si estás en la raíz del repositorio y el `pom.xml` está dentro de `backend`, entra primero en esa carpeta.

**Importante:** Maven Surefire ejecuta normalmente los tests unitarios. Si más adelante separas los tests de integración mediante Maven Failsafe, podrás ejecutarlos con:

```bash
mvn verify
```

# 13. ¿Qué tests desarrollaría primero en LoanManager?

Te propongo este orden, adaptado a tus requisitos.

| Orden | Test | Qué aprenderás |
|---|---|---|
| 1 | `CalculadoraCapitalTest` | JUnit y aserciones |
| 2 | `CrearClienteCasoUsoTest` | Mockito y mocks |
| 3 | `ControladorClienteTest` | MockMvc y HTTP |
| 4 | `RepositorioClienteJpaTest` | Testcontainers y PostgreSQL |
| 5 | `CalculadorAmortizacionFrancesaTest` | Tests financieros y redondeos |
| 6 | `TransicionEstadoPrestamoTest` | Reglas de negocio |
| 7 | `SeguridadClienteTest` | Roles y permisos |
| 8 | `RegistrarPagoCasoUsoTest` | Pagos e idempotencia |
| 9 | `AuditoriaIntegracionTest` | Transacciones y trazabilidad |
| 10 | `CicloPrestamoE2ETest` | Flujo completo |

Este orden sigue la evolución funcional de clientes, préstamos, seguridad, pagos y auditoría que has establecido en tu backlog.

## 14. Un consejo importante: no pruebes únicamente casos correctos

Por ejemplo, cuando desarrolles el simulador de préstamos, no basta con comprobar que calcula correctamente una cuota.

Deberías comprobar también:

**Casos normales**

- Capital positivo.
- Interés positivo.
- Plazo válido.
- Número correcto de cuotas.

**Casos límite**

- Interés del 0 %.
- Capital muy pequeño.
- Plazo de un mes.
- Diferencias de redondeo.

**Casos incorrectos**

- Capital negativo.
- Capital cero.
- Plazo cero.
- Interés fuera de los límites permitidos.

**Reglas financieras**

- El capital pendiente nunca es negativo.
- La suma del principal amortizado coincide con el capital inicial.
- El último saldo es cero.
- Los intereses se calculan sobre el capital pendiente.

Estas comprobaciones son especialmente importantes en tu aplicación porque maneja importes financieros.

# 15. Mi recomendación para empezar

No intentaría implementar los diez tipos de pruebas de golpe.

**Tu primer ejercicio debería ser este:**

1. Comprueba que tienes `spring-boot-starter-test` en Maven.
2. Crea `CalculadoraCapitalTest`.
3. Escribe un test que compruebe el cálculo correcto.
4. Escribe otro que compruebe una excepción.
5. Ejecuta ambos desde IntelliJ.
6. Modifica intencionadamente la implementación para que uno falle.
7. Comprueba que JUnit detecta el error.
8. Corrige el código y vuelve a ejecutarlos.

Después, pasa a Mockito y prueba `CrearClienteCasoUso`.

La idea es que entiendas progresivamente:

**JUnit → Mockito → MockMvc → Testcontainers → Spring Security Test → E2E**

No necesitas dominar todas estas herramientas antes de empezar a utilizarlas.

### ¿Qué considero más importante en tu caso?

Dado que LoanManager está organizado en **API, aplicación, dominio e infraestructura**, tienes una arquitectura especialmente adecuada para aprender testing.

Cada capa tiene responsabilidades diferentes y, por tanto, pruebas diferentes:

- **Dominio:** comprobar reglas bancarias.
- **Aplicación:** comprobar casos de uso y coordinación.
- **API:** comprobar validaciones y respuestas HTTP.
- **Infraestructura:** comprobar persistencia e integraciones.
- **Seguridad:** comprobar accesos y permisos.

**Mi consejo final:** empieza escribiendo tests sobre el módulo Cliente que ya has diseñado. Cuando lo domines, el simulador de amortización francesa será el mejor ejercicio para profundizar en testing de reglas de negocio, porque podrás comprobar resultados económicos concretos y detectar errores de cálculo o redondeo.
