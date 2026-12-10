Alejandro, teniendo en cuenta que ya tienes conocimientos de Java y Spring Boot, pero todavía no has trabajado con seguridad, mi recomendación es que **aprendas a implementar la seguridad directamente sobre LoanManager, paso a paso y sin introducir demasiadas tecnologías a la vez**.

He revisado tu documento Hazme lo mismo con la, donde definiste los requisitos de seguridad RF\-10.01 a RF\-10.13, así como la arquitectura inicial de la aplicación.

Te voy a explicar:

1. Qué necesitas entender antes de programar.
2. Qué tecnologías utilizar.
3. Cómo implementar cada parte.
4. Qué clases debes crear en tu arquitectura.
5. En qué orden desarrollarlo.
6. Cómo comprobar que realmente funciona.

# 1\. Primero: ¿cómo funciona la seguridad de una aplicación?

Imagina que LoanManager es una aplicación utilizada por empleados de un banco.

Tienes tres usuarios:

- **Administrador:** gestiona usuarios y permisos.
- **Gestor:** crea clientes, aprueba préstamos y registra pagos.
- **Consulta:** únicamente consulta información.

Tu aplicación debe resolver tres problemas diferentes.

### A. Autenticación: ¿quién eres?

Un usuario introduce:

```Json
{
  "username": "gestor01",
  "password": "MiContraseñaSegura"
}
```

LoanManager comprueba que las credenciales son correctas.

Si lo son, permite establecer una sesión autenticada.

### B. Autorización: ¿qué puedes hacer?

El usuario `gestor01` intenta registrar un pago.

La aplicación comprueba:

- ¿Está autenticado?
- ¿Tiene el rol GESTOR?
- ¿Puede registrar pagos?

Si cumple las condiciones, permite ejecutar la operación.

Si no tiene permisos, devuelve:

`HTTP 403 Forbidden`

### C. Control de acceso: ¿qué información puedes consultar?

Imagina que un usuario puede consultar préstamos, pero únicamente los correspondientes a su oficina.

Aunque tenga rol CONSULTA, no debería poder acceder a préstamos de otras oficinas.

**Esto es importante: tener permiso para consultar préstamos no significa necesariamente poder consultar cualquier préstamo.**

Para tu MVP puedes permitir que los tres roles consulten toda la cartera, tal como contempla tu documentación.

---

# 2\. ¿Qué tecnologías necesitas?

Para implementar la seguridad inicial utilizaría estas:

| Tecnología | Para qué sirve |
| --- | --- |
| Spring Security | Controlar autenticación y permisos |
| Spring Data JPA | Consultar usuarios y roles |
| PostgreSQL | Almacenar usuarios y contraseñas protegidas |
| BCrypt | Generar hashes seguros de contraseñas |
| JWT | Identificar peticiones autenticadas |
| Spring Security Test | Comprobar permisos y accesos |
| Flyway | Crear las tablas de seguridad |

**No necesitas aprenderlas todas simultáneamente.**

Mi recomendación es empezar por Spring Security y BCrypt.

Después incorporar JWT.

Para comprenderlo mejor, piensa en Spring Security como un vigilante situado delante de los controladores de tu API.

Cuando llega una petición, comprueba si puede pasar.

---

# 3\. Paso 1: crear las entidades de seguridad

Lo primero es representar los usuarios dentro de LoanManager.

En tu arquitectura ya habías definido tres tablas:

- `usuarios`
- `roles`
- `usuarios_roles`

Estas tablas permiten identificar usuarios y asignarles diferentes permisos.

## 3.1. Crear la entidad Usuario

Puedes comenzar con:

```Java
@Entity
@Table(name = "usuarios")
public class EntidadUsuarioJpa {
    @Id
    private UUID id;
    @Column(unique = true, nullable = false)
    private String nombreUsuario;
    @Column(nullable = false)
    private String passwordHash;
    @Enumerated(EnumType.STRING)
    private EstadoUsuario estado;
    // Getters y setters
}

```

`    // Getters y setters}`

El estado del usuario será:

```Java
public enum EstadoUsuario {
    PENDIENTE_ACTIVACION,
    ACTIVO,
    BLOQUEADO,
    INACTIVO
}
```

**¿Qué estás consiguiendo?**

Que LoanManager pueda almacenar usuarios e identificar si tienen permitido acceder.

Todavía no estamos autenticando a nadie.

Solo estamos preparando los datos.

## 3.2. Crear los roles

```Java
public enum Rol {
    ADMIN,
    GESTOR,
    CONSULTA
}
```

Posteriormente crearás `EntidadRolJpa` y la relación entre usuarios y roles.

Por ejemplo:

- gestor01 → GESTOR
- administrador01 → ADMIN
- auditor01 → CONSULTA

Estos son los tres roles establecidos en tus requisitos funcionales.

---

# 4\. Paso 2: proteger las contraseñas

Aquí aparece uno de los conceptos de seguridad más importantes.

**Nunca debes guardar las contraseñas directamente en PostgreSQL.**

Imagina que un usuario introduce:

`MiContraseñaSegura123`

No debes guardar ese valor.

Debes guardar un hash generado mediante un algoritmo específico para contraseñas.

## ¿Qué es un hash?

Es una transformación unidireccional.

La aplicación puede comprobar si una contraseña coincide con su hash, pero no necesita recuperar la contraseña original.

Spring Security proporciona una herramienta para hacerlo.

### Implementación

Crea esta clase:

```Java
@Configuration
public class ConfiguracionContrasenas {
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

```

`    @Bean    public PasswordEncoder passwordEncoder() {        return new BCryptPasswordEncoder();    }}`

Ahora, cuando crees un usuario:

```Java
String hash = passwordEncoder.encode(
    "MiContraseñaSegura123"
);
```

Guardarás `hash` en PostgreSQL.

Para comprobar una contraseña:

```Java
boolean correcta = passwordEncoder.matches(
    contrasenaIntroducida,
    usuario.getPasswordHash()
);

```

Si coincide, devuelve `true`.

**No tienes que programar tú mismo el algoritmo criptográfico.**

Spring Security ya proporciona esa funcionalidad.

---

# 5\. Paso 3: implementar Spring Security

Este es el primer paso donde realmente comenzarás a proteger la aplicación.

## 5.1. Añadir la dependencia

En tu proyecto Spring Boot, incorpora:

```Xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
```

Al añadir Spring Security, Spring Boot protege los endpoints por defecto.

Ahora debes configurar qué operaciones pueden realizar los usuarios.

## 5.2. Crear ConfiguracionSeguridad

Dentro de tu paquete:

`com.alejandro.gestorprestamos.seguridad`

Crea:

`ConfiguracionSeguridad.java`

Ejemplo inicial:

```Java
@Configuration
@EnableMethodSecurity
public class ConfiguracionSeguridad {
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/api/v1/health"
                ).permitAll()
                .requestMatchers(
                    "/api/v1/usuarios/**"
                ).authenticated()
                .requestMatchers(
                    "/api/v1/clientes/**"
                ).authenticated()
                .anyRequest().authenticated()
            )
            .httpBasic(Customizer.withDefaults());
        return http.build();
    }
}

```

`        return http.build();    }}`

Este ejemplo utiliza **HTTP Basic únicamente como primer ejercicio local**, para comprender la autenticación sin añadir todavía JWT.

No es la configuración definitiva para producción. Mantén CSRF habilitado en este ejercicio y utiliza HTTPS cuando transmitas credenciales fuera de localhost.

### ¿Qué significa?

`permitAll()`

Permite acceder sin autenticación.

`authenticated()`

Exige que el usuario esté identificado.

`anyRequest().authenticated()`

Protege cualquier endpoint que no hayas configurado expresamente.

**Importante:** todavía necesitas conectar Spring Security con los usuarios almacenados en PostgreSQL.

Eso lo haremos mediante `UserDetailsService`.

---

# 6\. Paso 4: conectar Spring Security con PostgreSQL

Hasta ahora tienes:

- Usuarios almacenados.
- Contraseñas protegidas.
- Spring Security configurado.

Pero falta algo.

**¿Cómo sabe Spring Security qué usuarios existen?**

Mediante `UserDetailsService`.

Esta interfaz permite recuperar los datos necesarios para autenticar un usuario.

Por ejemplo:

```Java
@Service
public class ServicioDetallesUsuario
        implements UserDetailsService {
    private final RepositorioUsuarioJpa repositorio;
    public ServicioDetallesUsuario(
            RepositorioUsuarioJpa repositorio) {
        this.repositorio = repositorio;
    }
    @Override
    public UserDetails loadUserByUsername(
            String username) {
        var usuario = repositorio
            .findByNombreUsuario(username)
            .orElseThrow(() ->
                new UsernameNotFoundException(
                    "Credenciales incorrectas"
                )
            );
        return User.builder()
            .username(usuario.getNombreUsuario())
            .password(usuario.getPasswordHash())
            .disabled(
                usuario.getEstado() != EstadoUsuario.ACTIVO
            )
            .authorities("ROLE_GESTOR")
            .build();
    }
}

```

`        return User.builder()            .username(usuario.getNombreUsuario())            .password(usuario.getPasswordHash())            .disabled(                usuario.getEstado() != EstadoUsuario.ACTIVO            )            .authorities("ROLE_GESTOR")            .build();    }}`

**Atención:** el rol `ROLE_GESTOR` está fijado únicamente para simplificar este ejemplo.

En la implementación real deberás recuperar los roles asignados al usuario desde PostgreSQL y convertirlos en autoridades de Spring Security.

También tendrás que tratar correctamente los estados BLOQUEADO e INACTIVO.

Con esta integración, Spring Security puede consultar tus usuarios y verificar sus credenciales.

---

# 7\. Paso 5: implementar permisos por roles

Ahora vamos a conseguir que los usuarios tengan diferentes capacidades.

En tus requisitos se establece que:

| Operación | CONSULTA | GESTOR | ADMIN |
| --- | --- | --- | --- |
| Consultar clientes | ✅ | ✅ | ✅ |
| Crear clientes | ❌ | ✅ | ✅ |
| Crear préstamos | ❌ | ✅ | ✅ |
| Registrar pagos | ❌ | ✅ | ✅ |
| Gestionar usuarios | ❌ | ❌ | ✅ |

Spring Security permite controlar estos permisos mediante anotaciones.

### Ejemplo: crear un cliente

```Java
@PreAuthorize("hasAnyRole('GESTOR', 'ADMIN')")
@PostMapping("/api/v1/clientes")
public ResponseEntity<?> crearCliente(
        @RequestBody PeticionCrearCliente peticion) {
    // Ejecutar CrearClienteCasoUso
}

```

`    // Ejecutar CrearClienteCasoUso}`

Esto significa:

**Solo los usuarios con rol GESTOR o ADMIN pueden ejecutar este método.**

Si un usuario CONSULTA intenta acceder:

`HTTP 403 Forbidden`

Para operaciones importantes, también puedes aplicar `@PreAuthorize` directamente en los casos de uso o servicios de aplicación.

Así proteges la operación aunque posteriormente sea invocada desde otro controlador.

---

# 8\. Paso 6: incorporar JWT

Una vez entiendas lo anterior, introduciría JWT.

Aquí ya pasarías a un modelo más apropiado para tu API REST.

## ¿Qué es JWT?

JWT significa JSON Web Token.

Es un token firmado que permite transmitir información sobre la identidad del usuario.

Piensa en él como una credencial temporal.

El usuario inicia sesión y recibe un token.

Posteriormente utiliza ese token para acceder a los endpoints protegidos.

### Ejemplo

El usuario realiza:

```HTTP
POST /api/v1/auth/login
```

Con:

```Json
{
  "username": "gestor01",
  "password": "MiContraseñaSegura123"
}
```

El backend:

1. Busca al usuario.
2. Comprueba la contraseña.
3. Verifica que está activo.
4. Recupera sus roles.
5. Genera un JWT firmado.
6. Devuelve el token.

En las siguientes peticiones:

```HTTP
GET /api/v1/prestamos
Authorization: Bearer TOKEN_JWT
```

Spring Security verifica el token antes de permitir el acceso.

### ¿Qué debes implementar?

En tu módulo `seguridad`:

- `ServicioAutenticacion`
- `ServicioJwt`
- `ControladorAutenticacion`
- `ConfiguracionSeguridad`

Para validar JWT utilizaría el soporte **OAuth2 Resource Server de Spring Security**, en lugar de implementar manualmente la comprobación de firmas.

Tendrás que configurar:

- Clave de firma protegida.
- Algoritmo permitido.
- Emisor del token.
- Audiencia.
- Fecha de expiración.
- Conversión de roles JWT a autoridades de Spring.

No basta con decodificar el token: debes validar su firma y sus condiciones de uso.

---

# 9\. Paso 7: implementar el resto de requisitos de seguridad

Cuando ya funcionen autenticación y autorización, continuaría con los requisitos restantes.

| Requisito | Cómo implementarlo |
| --- | --- |
| Crear usuarios | Caso de uso administrativo y JPA |
| Cambiar contraseña | Verificar contraseña actual y generar nuevo hash |
| Bloquear usuarios | Actualizar estado y comprobarlo al autenticar |
| Cerrar sesión | Revocar la sesión o credencial correspondiente |
| Proteger datos | DTO específicos y minimización de información |
| Validar entradas | Jakarta Bean Validation |
| Evitar SQL Injection | Consultas parametrizadas con JPA |
| Limitar intentos | Rate limiting y control de intentos fallidos |
| Registrar accesos | Eventos de auditoría de seguridad |
| Proteger comunicaciones | HTTPS |
| Gestionar secretos | Variables de entorno y gestor de secretos |

Estas funcionalidades corresponden a los requisitos operativos y técnicos de tu especificación.

### Dos consideraciones importantes

**Primera: JWT y cierre de sesión**

Si utilizas JWT sin estado, cerrar sesión en el navegador no invalida automáticamente el token.

Para cumplir tu requisito de revocación necesitarás una estrategia adicional, como sesiones revocables o tokens de acceso cortos con renovación controlada.

**Segunda: React y CSRF**

Cuando incorpores React, tendrás que elegir cómo gestionar la autenticación.

- Si utilizas cookies de sesión, configura protección CSRF.
- Si utilizas tokens Bearer enviados explícitamente, puedes plantear una API sin estado con controles adecuados.

No desactives CSRF simplemente porque estés utilizando una API REST.

---

# 10\. ¿Cómo organizaría las clases?

Respetando tu arquitectura modular en español, mantendría esta separación:

```PlainText
com.alejandro.gestorprestamos
│
├── usuario
│   ├── api
│   │   └── ControladorUsuario
│   │
│   ├── aplicacion
│   │   ├── CrearUsuarioCasoUso
│   │   ├── ModificarRolesCasoUso
│   │   └── CambiarContrasenaCasoUso
│   │
│   ├── dominio
│   │   ├── Usuario
│   │   ├── Rol
│   │   └── EstadoUsuario
│   │
│   └── infraestructura
│       ├── EntidadUsuarioJpa
│       ├── EntidadRolJpa
│       └── RepositorioUsuarioJpa
│
├── seguridad
│   ├── ConfiguracionSeguridad
│   ├── ServicioDetallesUsuario
│   ├── ServicioAutenticacion
│   ├── ServicioJwt
│   └── ControladorAutenticacion
│
└── auditoria
    ├── aplicacion
    ├── dominio
    └── infraestructura
```

Esta estructura sigue la separación entre `usuario`, `seguridad` y `auditoria` definida en tu arquitectura.

La idea es sencilla:

- **Usuario:** administra las cuentas.
- **Seguridad:** identifica y autoriza.
- **Auditoría:** registra lo que ocurre.

---

# 11\. ¿Cómo comprobar que la seguridad funciona?

No basta con que puedas iniciar sesión.

Tienes que intentar acceder de formas que deberían estar prohibidas.

Por ejemplo:

| Prueba | Resultado esperado |
| --- | --- |
| Login correcto | Acceso permitido |
| Contraseña incorrecta | HTTP 401 |
| Usuario inactivo | Acceso rechazado |
| CONSULTA intenta crear cliente | HTTP 403 |
| GESTOR intenta administrar usuarios | HTTP 403 |
| ADMIN crea usuario | Operación permitida |
| JWT caducado | HTTP 401 |
| JWT manipulado | HTTP 401 |
| Petición sin autenticación | HTTP 401 |
| Acceso a préstamo no autorizado | Acceso denegado |

Estas pruebas están contempladas en los casos CP\-SEG\-01 a CP\-SEG\-20 de tu documento.

Utilizaría:

- JUnit 5.
- Spring Security Test.
- MockMvc.
- Testcontainers para las pruebas contra PostgreSQL.

---

# 12\. Mi roadmap de implementación para ti

Te propongo dividir el trabajo en pequeños ejercicios.

### Fase 1. Aprender los fundamentos

**Objetivo:** entender autenticación y autorización.

1. Aprender qué es Spring Security.
2. Añadir su dependencia.
3. Proteger un endpoint.
4. Probar HTTP Basic en local.
5. Utilizar `@PreAuthorize`.

**Resultado:** comprendes cómo Spring Security permite o rechaza peticiones.

### Fase 2. Usuarios y contraseñas

**Objetivo:** autenticar usuarios almacenados en PostgreSQL.

1. Crear las tablas mediante Flyway.
2. Crear Usuario y Rol.
3. Implementar PasswordEncoder.
4. Implementar UserDetailsService.
5. Crear un administrador inicial mediante un mecanismo seguro de inicialización.
6. Probar autenticación con usuarios reales.

**Resultado:** LoanManager reconoce usuarios almacenados en su base de datos.

### Fase 3. Roles y permisos

**Objetivo:** controlar qué operaciones puede realizar cada usuario.

1. Recuperar los roles desde PostgreSQL.
2. Configurar las autoridades de Spring Security.
3. Proteger endpoints.
4. Proteger casos de uso sensibles.
5. Implementar pruebas de autorización.

**Resultado:** CONSULTA, GESTOR y ADMIN tienen permisos diferentes.

### Fase 4. JWT

**Objetivo:** autenticar peticiones mediante tokens.

1. Comprender la estructura JWT.
2. Implementar el login.
3. Generar tokens firmados.
4. Validarlos con Spring Security.
5. Configurar expiración.
6. Probar tokens inválidos y caducados.

**Resultado:** puedes consumir la API desde Postman utilizando un token.

### Fase 5. Seguridad operativa

**Objetivo:** completar los requisitos de gestión de usuarios.

1. Cambio de contraseña.
2. Bloqueo y desactivación.
3. Revocación de sesiones.
4. Limitación de intentos.
5. Auditoría de seguridad.
6. Protección de datos y secretos.

### Fase 6. Integración con React y despliegue

**Objetivo:** proteger la aplicación completa.

1. Implementar el formulario de login.
2. Gestionar la sesión de forma segura.
3. Mostrar funcionalidades según permisos.
4. Configurar HTTPS.
5. Configurar CORS y CSRF según corresponda.
6. Añadir controles de seguridad al pipeline CI/CD.

---

## 13\. ¿Por dónde empezaría exactamente?

**No empezaría directamente implementando JWT.**

Aunque aparezca como requisito prioritario, hacerlo sin entender primero Spring Security puede complicarte innecesariamente el desarrollo.

Tu primer ejercicio debería ser muy concreto:

**Conseguir que un usuario GESTOR pueda crear un cliente y que un usuario CONSULTA no pueda hacerlo.**

Para ello solo necesitas:

1. Spring Security.
2. Dos usuarios de prueba.
3. BCrypt.
4. Una configuración de seguridad.
5. Un controlador protegido.
6. Una prueba desde Postman.

Cuando eso funcione, ya habrás comprendido la base de la autenticación y autorización.

Después podrás sustituir la autenticación HTTP Basic de laboratorio por JWT, conectar los usuarios con PostgreSQL y avanzar hacia los demás requisitos.

### Formación que te recomiendo

En tu documento Formación aparece el curso **Authentication and Authorization in Spring Boot 4 Using OAuth2**, disponible a través de Degreed/Pluralsight. Puede servirte para profundizar después de los primeros ejercicios, aunque deberás adaptar los ejemplos a la versión de Spring Boot de LoanManager.

**Mi recomendación final:** trata la seguridad como otro módulo funcional de LoanManager. Primero consigue identificar usuarios, después controlar permisos y finalmente proteger sesiones, datos e infraestructura. Así aprenderás qué hace cada componente y por qué lo necesitas, en lugar de limitarte a copiar una configuración de Spring Security.

