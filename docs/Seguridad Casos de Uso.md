# LoanManager: Requisitos funcionales, casos de uso e historias de usuario de seguridad

Alejandro, vamos a definir el módulo de **seguridad de LoanManager** con el mismo nivel de detalle que hemos utilizado para auditoría, manteniendo la estructura de requisitos funcionales, casos de uso, historias de usuario, criterios de aceptación y arquitectura técnica.

Partiremos del requisito **RF\-10: Gestión de usuarios y permisos**, que ya contempla autenticación, autorización y los roles `ADMIN`, `GESTOR` y `CONSULTA`. Lo ampliaremos para cubrir también la protección de las APIs, las credenciales, las sesiones y los datos financieros.

La propuesta mantiene el stack definido para LoanManager: **Java 21, Spring Boot, Spring Security, JWT y PostgreSQL**, así como su arquitectura modular en español.

---

# 1\. Objetivo funcional

El módulo de seguridad de LoanManager deberá garantizar que únicamente los usuarios debidamente identificados y autorizados puedan acceder a las funcionalidades y a la información de la aplicación.

Su finalidad será proteger los datos personales y financieros, impedir operaciones no autorizadas y garantizar la integridad de las operaciones bancarias.

La seguridad deberá responder a cinco preguntas:

1. **¿Quién accede?** Identificación del usuario.
2. **¿Puede acceder?** Autenticación.
3. **¿Qué puede hacer?** Autorización y permisos.
4. **¿A qué información puede acceder?** Control de acceso a recursos.
5. **¿Cómo se protege la información?** Protección de credenciales, comunicaciones y datos.

## 1.1. Conceptos principales

| Concepto | Funcionalidad |
| --- | --- |
| Autenticación | Verificar la identidad del usuario. |
| Autorización | Determinar qué operaciones puede realizar. |
| Roles | Agrupar permisos según las responsabilidades del usuario. |
| JWT | Representar de forma firmada la identidad y las autorizaciones de una sesión. |
| Contraseña cifrada mediante hash | Proteger las credenciales almacenadas. |
| Control de acceso | Impedir operaciones y consultas no autorizadas. |
| Auditoría de seguridad | Registrar eventos relevantes de autenticación y autorización. |

**Importante:** autenticación y autorización son conceptos diferentes.

Un usuario puede iniciar sesión correctamente y, aun así, no tener permiso para aprobar un préstamo.

---

# 2\. Requisitos funcionales de seguridad

Los siguientes requisitos amplían el RF\-10 existente.

## RF\-10.01. Registro y creación de usuarios

**Prioridad: P0**

El sistema deberá permitir crear usuarios autorizados para utilizar LoanManager.

### Reglas funcionales

- Cada usuario tendrá un identificador UUID.
- El nombre de usuario será único.
- El correo electrónico será único cuando se utilice como identificador de acceso.
- Los usuarios se crearán con un estado definido.
- Cada usuario tendrá al menos un rol.
- Las contraseñas nunca se almacenarán en texto plano.
- Solo un administrador podrá crear usuarios en la primera versión.

### Estados propuestos

```Java
public enum EstadoUsuario {
    PENDIENTE_ACTIVACION,
    ACTIVO,
    BLOQUEADO,
    INACTIVO
}
```

**Regla de negocio:** un usuario que no esté en estado `ACTIVO` no podrá iniciar sesión.

---

## RF\-10.02. Autenticación de usuarios

**Prioridad: P0**

El sistema deberá permitir que los usuarios se autentiquen mediante sus credenciales.

### Reglas funcionales

- El usuario introducirá su identificador y contraseña.
- El sistema comprobará las credenciales.
- Verificará que la cuenta esté activa.
- Si la autenticación es correcta, establecerá una sesión autenticada.
- Si es incorrecta, rechazará el acceso.
- No revelará si el usuario existe cuando las credenciales sean incorrectas.

### Ejemplo

Un usuario intenta iniciar sesión:

```Json
{
  "username": "gestor01",
  "password": "********"
}
```

Si las credenciales son correctas, el sistema devolverá la información necesaria para establecer la sesión.

**Recomendación técnica:** para el backend inicial puedes utilizar JWT de acceso de corta duración. Cuando incorpores React, conviene decidir expresamente cómo se almacenarán y renovarán las credenciales.

---

## RF\-10.03. Gestión de tokens JWT

**Prioridad: P0**

El sistema deberá utilizar tokens de acceso para identificar las peticiones autenticadas.

### Reglas funcionales

- Los tokens deberán estar firmados mediante un algoritmo seguro.
- Tendrán una fecha de expiración.
- Identificarán al usuario.
- Incluirán los permisos necesarios o permitirán recuperarlos.
- Se comprobará su firma y validez en cada petición protegida.
- No deberán contener contraseñas ni datos personales innecesarios.

### Información habitual

```Json
{
  "sub": "usuario-uuid",
  "roles": ["GESTOR"],
  "iat": 1796300000,
  "exp": 1796300900,
  "iss": "loanmanager"
}
```

Los valores temporales son ilustrativos.

### Validaciones

El sistema deberá comprobar:

- Firma.
- Expiración.
- Emisor.
- Audiencia, cuando corresponda.
- Estado de la cuenta y vigencia de permisos según la estrategia de revocación.

**Importante:** un JWT firmado no implica que su contenido esté cifrado.

---

## RF\-10.04. Autorización basada en roles

**Prioridad: P0**

El sistema deberá controlar las operaciones disponibles según los roles asignados.

Mantendremos los tres roles definidos en la arquitectura original.

### Matriz de permisos

| Operación | CONSULTA | GESTOR | ADMIN |
| --- | --- | --- | --- |
| Consultar clientes | ✅ | ✅ | ✅ |
| Crear clientes | ❌ | ✅ | ✅ |
| Modificar clientes | ❌ | ✅ | ✅ |
| Consultar préstamos | ✅ | ✅ | ✅ |
| Crear préstamos | ❌ | ✅ | ✅ |
| Aprobar préstamos | ❌ | ✅ | ✅ |
| Activar préstamos | ❌ | ✅ | ✅ |
| Consultar cuotas | ✅ | ✅ | ✅ |
| Registrar pagos | ❌ | ✅ | ✅ |
| Consultar impagos | ✅ | ✅ | ✅ |
| Gestionar usuarios | ❌ | ❌ | ✅ |
| Asignar roles | ❌ | ❌ | ✅ |
| Consultar auditoría completa | ❌ | ❌ | ✅ |

Esta matriz representa la política inicial propuesta.

### Regla fundamental

**La autorización deberá comprobarse siempre en el backend.**

Ocultar un botón en React no impide que alguien invoque directamente el endpoint correspondiente.

---

## RF\-10.05. Gestión de roles

**Prioridad: P1**

El sistema deberá permitir a los administradores asignar y retirar roles.

### Reglas funcionales

- Un usuario podrá tener varios roles.
- Solo ADMIN podrá modificar asignaciones.
- Los roles deberán existir previamente.
- Los cambios deberán registrarse en auditoría.
- No se permitirá eliminar el último administrador activo.
- Los cambios de permisos deberán aplicarse sin mantener autorizaciones obsoletas.

### Ejemplo

Un administrador modifica los roles de un usuario:

```Json
{
  "roles": ["GESTOR"]
}
```

El usuario pasará a disponer de los permisos correspondientes.

---

## RF\-10.06. Cambio de contraseña

**Prioridad: P1**

Los usuarios podrán modificar su contraseña.

### Reglas funcionales

- Se solicitará la contraseña actual.
- Se validará la nueva contraseña.
- No podrá coincidir con la actual.
- Se almacenará utilizando un hash seguro.
- Se registrará el cambio en auditoría sin conservar las contraseñas.
- Se invalidarán las sesiones o tokens afectados según la política definida.

### Política recomendada

Para LoanManager utilizaría:

- Longitud mínima de 12 caracteres.
- Permitir frases de contraseña.
- Rechazar contraseñas conocidas como comprometidas.
- No exigir cambios periódicos arbitrarios.
- Limitar intentos de autenticación.

---

## RF\-10.07. Bloqueo y desactivación de usuarios

**Prioridad: P1**

El sistema deberá permitir bloquear o desactivar cuentas.

### Reglas funcionales

- Un administrador podrá desactivar usuarios.
- Las cuentas desactivadas no podrán autenticarse.
- Los usuarios bloqueados no podrán iniciar nuevas sesiones.
- El bloqueo y la desactivación deberán quedar auditados.
- La desactivación no eliminará el histórico de operaciones del usuario.

### Consideración

El bloqueo temporal por intentos fallidos y la desactivación administrativa son operaciones diferentes.

Conviene tratarlas de forma independiente.

---

## RF\-10.08. Cierre de sesión y revocación

**Prioridad: P1**

El sistema deberá permitir finalizar una sesión autenticada.

### Reglas funcionales

- El usuario podrá cerrar sesión.
- Se invalidará la credencial de sesión correspondiente.
- Los tokens de renovación, si existen, deberán revocarse.
- No se permitirá reutilizar una sesión revocada.
- El cierre de sesión deberá funcionar desde React y desde la API.

**Importante:** eliminar un JWT del navegador no lo invalida automáticamente en el servidor.

Para conseguir una revocación efectiva puedes utilizar sesiones de servidor, una lista de revocación o tokens de acceso cortos combinados con refresh tokens revocables.

---

## RF\-10.09. Protección de endpoints REST

**Prioridad: P0**

Todos los endpoints deberán estar protegidos salvo aquellos expresamente declarados públicos.

### Reglas

- Autenticación obligatoria por defecto.
- Autorización según operación.
- Rechazo de credenciales inválidas.
- Rechazo de permisos insuficientes.
- Validación de parámetros.
- Respuestas de error homogéneas.

### Códigos HTTP

| Código | Significado |
| --- | --- |
| 400 | Petición inválida |
| 401 | Usuario no autenticado o credenciales inválidas |
| 403 | Usuario autenticado sin autorización |
| 404 | Recurso inexistente o no revelado |
| 409 | Conflicto de negocio |
| 429 | Límite de peticiones superado |

---

## RF\-10.10. Protección de datos personales y financieros

**Prioridad: P0**

El sistema deberá impedir la exposición innecesaria de información sensible.

### Reglas funcionales

- No devolver contraseñas ni hashes en los DTO.
- No incluir tokens en logs.
- Limitar los datos personales devueltos.
- Validar el acceso a cada recurso solicitado.
- Utilizar HTTPS en entornos desplegados.
- Evitar mostrar errores internos de base de datos.
- Aplicar políticas de retención y minimización de datos.

### Ejemplo

Un usuario autorizado consulta un cliente.

El sistema devuelve únicamente los campos necesarios para la funcionalidad solicitada.

No debe devolver información interna de autenticación ni campos sensibles ajenos a la consulta.

---

## RF\-10.11. Control de acceso a recursos

**Prioridad: P0**

La aplicación deberá comprobar que un usuario puede acceder al recurso concreto que solicita.

Esto es especialmente importante para evitar vulnerabilidades de tipo **IDOR/BOLA**, donde un usuario cambia un identificador en la URL para acceder a datos ajenos.

### Ejemplo

```HTTP
GET /api/v1/prestamos/{id}
```

No basta con comprobar que el usuario tiene rol CONSULTA.

También debe comprobarse que está autorizado a consultar ese préstamo.

Para el MVP, puedes permitir a los tres roles consultar toda la cartera, si esa es la política funcional elegida. Cuando existan oficinas, carteras o gestores asignados, tendrás que introducir restricciones por ámbito.

---

## RF\-10.12. Protección frente a ataques comunes

**Prioridad: P0**

LoanManager deberá incorporar controles frente a vulnerabilidades habituales.

### Controles

- Validación de entrada mediante Jakarta Bean Validation.
- Consultas SQL parametrizadas.
- Protección frente a inyección SQL.
- Protección frente a XSS.
- Configuración restrictiva de CORS.
- Protección CSRF cuando se utilicen cookies autenticadas.
- Limitación de intentos de autenticación.
- Limitación del tamaño de las peticiones.
- Cabeceras HTTP de seguridad.
- Gestión controlada de excepciones.

No desactivaría CSRF indiscriminadamente: su necesidad depende del mecanismo de autenticación utilizado.

---

## RF\-10.13. Auditoría de seguridad

**Prioridad: P1**

El sistema deberá registrar los eventos de seguridad relevantes.

Se auditarán:

- Inicios de sesión correctos.
- Intentos fallidos.
- Bloqueos.
- Desactivaciones.
- Cambios de contraseña.
- Modificaciones de roles.
- Accesos denegados relevantes.
- Revocaciones de sesiones.

Este requisito complementa **RF\-11.10**, definido en Requisitos de Auditoría para LoanManager.

Los eventos fallidos deberán registrarse de forma independiente de las transacciones de negocio.

---

# 3\. Casos de uso

Como los casos de uso de auditoría llegan hasta **CU\-39**, continuaremos la numeración desde CU\-40.

| ID | Caso de uso | Actor | Prioridad |
| --- | --- | --- | --- |
| CU\-40 | Crear usuario | ADMIN | P0 |
| CU\-41 | Iniciar sesión | Usuario | P0 |
| CU\-42 | Validar token de acceso | Sistema | P0 |
| CU\-43 | Autorizar operación | Sistema | P0 |
| CU\-44 | Consultar perfil propio | Usuario | P0 |
| CU\-45 | Asignar y retirar roles | ADMIN | P1 |
| CU\-46 | Cambiar contraseña | Usuario | P1 |
| CU\-47 | Bloquear o desactivar usuario | ADMIN | P1 |
| CU\-48 | Cerrar sesión | Usuario | P1 |
| CU\-49 | Revocar credenciales | Sistema / ADMIN | P1 |
| CU\-50 | Controlar acceso a recursos | Sistema | P0 |
| CU\-51 | Registrar eventos de seguridad | Sistema | P1 |
| CU\-52 | Recuperar acceso a una cuenta | Usuario | P2 |
| CU\-53 | Gestionar autenticación multifactor | Usuario | P2 |

Los casos CU\-41 y CU\-45 amplían los casos existentes CU\-14 y CU\-15, respectivamente, sin sustituirlos.

---

# 4\. Casos de uso detallados

## CU\-41. Iniciar sesión

**Actor principal:** Usuario.

**Objetivo:** permitir que un usuario autorizado acceda a LoanManager.

### Precondiciones

- El usuario existe.
- Su cuenta está activa.
- Dispone de credenciales válidas.

### Flujo principal

1. El usuario introduce sus credenciales.
2. El sistema busca su cuenta.
3. Comprueba la contraseña.
4. Verifica el estado de la cuenta.
5. Recupera los roles asignados.
6. Establece una sesión autenticada.
7. Registra el acceso correcto.
8. Devuelve la respuesta de autenticación.

### Flujos alternativos

**A1. Contraseña incorrecta**

- Se rechaza la autenticación.
- Se devuelve HTTP 401.
- Se registra el intento fallido.

**A2. Usuario inactivo**

- Se rechaza la autenticación.
- No se crea ninguna sesión.
- Se registra el intento.

**A3. Límite de intentos superado**

- Se aplica el mecanismo de protección configurado.
- Se devuelve una respuesta controlada.
- Se registra el evento.

---

## CU\-43. Autorizar operación

**Actor principal:** Sistema.

**Objetivo:** verificar que un usuario puede ejecutar una funcionalidad.

### Flujo principal

1. El usuario realiza una petición.
2. Spring Security comprueba la autenticación.
3. Recupera las autorizaciones vigentes.
4. Comprueba el permiso requerido.
5. Verifica el acceso al recurso concreto.
6. Permite ejecutar el caso de uso.

### Flujo alternativo

Si el usuario no dispone de permisos:

- Se devuelve HTTP 403.
- No se ejecuta la operación.
- No se modifica ninguna entidad.
- Se registra el acceso denegado cuando corresponda.

---

## CU\-45. Gestionar roles

**Actor principal:** ADMIN.

**Objetivo:** administrar los permisos asignados a los usuarios.

### Flujo principal

1. El administrador selecciona un usuario.
2. Consulta sus roles actuales.
3. Solicita una modificación.
4. El sistema verifica sus permisos administrativos.
5. Valida los roles solicitados.
6. Actualiza las asignaciones.
7. Invalida las autorizaciones obsoletas.
8. Registra el cambio en auditoría.

### Flujo alternativo

Si un usuario GESTOR intenta modificar roles:

- Se devuelve HTTP 403.
- No se modifica la asignación.
- Se registra el intento no autorizado.

---

# 5\. Historias de usuario

Las historias de auditoría terminan en **HU\-30**, por lo que las historias de seguridad comenzarán en HU\-31.

## HU\-31. Crear usuarios

**Prioridad:** P0

**Caso de uso:** CU\-40

**Requisito:** RF\-10.01

**Historia de usuario**

Como administrador, quiero registrar usuarios y asignarles roles iniciales, para controlar quién puede utilizar LoanManager.

### Criterios de aceptación

- CA\-01: Solo ADMIN puede crear usuarios.
- CA\-02: No se permiten nombres de usuario duplicados.
- CA\-03: Las contraseñas se almacenan mediante hashes seguros.
- CA\-04: El usuario recibe un UUID.
- CA\-05: Se asigna un estado inicial.
- CA\-06: Se registra la creación en auditoría.

---

## HU\-32. Iniciar sesión

**Prioridad:** P0

**Caso de uso:** CU\-41

**Requisito:** RF\-10.02

**Historia de usuario**

Como usuario de LoanManager, quiero autenticarme mediante mis credenciales, para acceder a las funcionalidades que tengo autorizadas.

### Criterios de aceptación

- CA\-01: Las credenciales correctas permiten iniciar sesión.
- CA\-02: Las credenciales incorrectas devuelven HTTP 401.
- CA\-03: Los usuarios inactivos no pueden autenticarse.
- CA\-04: La respuesta no expone contraseñas ni hashes.
- CA\-05: Se registra el resultado de autenticación.

---

## HU\-33. Validar tokens de acceso

**Prioridad:** P0

**Caso de uso:** CU\-42

**Requisito:** RF\-10.03

**Historia de usuario**

Como sistema, quiero validar las credenciales de acceso de cada petición, para impedir el uso de tokens inválidos o expirados.

### Criterios de aceptación

- CA\-01: Se aceptan tokens válidos.
- CA\-02: Se rechazan tokens expirados.
- CA\-03: Se rechazan tokens manipulados.
- CA\-04: Se comprueba el emisor.
- CA\-05: No se aceptan algoritmos de firma no autorizados.
- CA\-06: Los tokens revocados se rechazan según la estrategia implementada.

---

## HU\-34. Controlar permisos por rol

**Prioridad:** P0

**Caso de uso:** CU\-43

**Requisito:** RF\-10.04

**Historia de usuario**

Como administrador, quiero que las funcionalidades estén restringidas según el rol del usuario, para evitar operaciones no autorizadas.

### Criterios de aceptación

- CA\-01: CONSULTA puede consultar préstamos.
- CA\-02: CONSULTA no puede registrar pagos.
- CA\-03: GESTOR puede crear préstamos.
- CA\-04: GESTOR no puede administrar usuarios.
- CA\-05: ADMIN puede gestionar usuarios.
- CA\-06: La autorización se comprueba en el backend.

---

## HU\-35. Consultar perfil propio

**Prioridad:** P0

**Caso de uso:** CU\-44

**Historia de usuario**

Como usuario autenticado, quiero consultar mi perfil y mis roles, para conocer mis datos y permisos dentro de LoanManager.

### Criterios de aceptación

- CA\-01: El usuario puede consultar su perfil.
- CA\-02: Se muestran sus roles.
- CA\-03: Se muestra su estado.
- CA\-04: No se devuelve información de autenticación sensible.
- CA\-05: Un usuario no autenticado recibe HTTP 401.

---

## HU\-36. Gestionar roles

**Prioridad:** P1

**Caso de uso:** CU\-45

**Requisito:** RF\-10.05

**Historia de usuario**

Como administrador, quiero asignar y retirar roles a los usuarios, para adaptar sus permisos a sus responsabilidades.

### Criterios de aceptación

- CA\-01: Solo ADMIN puede modificar roles.
- CA\-02: No se asignan roles inexistentes.
- CA\-03: Los cambios quedan persistidos.
- CA\-04: Los permisos modificados se aplican correctamente.
- CA\-05: Se auditan los cambios.
- CA\-06: No se puede dejar el sistema sin administradores activos.

---

## HU\-37. Cambiar contraseña

**Prioridad:** P1

**Caso de uso:** CU\-46

**Requisito:** RF\-10.06

**Historia de usuario**

Como usuario autenticado, quiero cambiar mi contraseña, para mantener protegida mi cuenta.

### Criterios de aceptación

- CA\-01: Se solicita la contraseña actual.
- CA\-02: Una contraseña actual incorrecta impide el cambio.
- CA\-03: La nueva contraseña debe cumplir la política establecida.
- CA\-04: Se almacena mediante un hash seguro.
- CA\-05: Se invalidan las sesiones afectadas.
- CA\-06: No se registran contraseñas en auditoría.

---

## HU\-38. Bloquear o desactivar usuarios

**Prioridad:** P1

**Caso de uso:** CU\-47

**Requisito:** RF\-10.07

**Historia de usuario**

Como administrador, quiero bloquear o desactivar usuarios, para impedir accesos cuando una cuenta ya no deba utilizarse.

### Criterios de aceptación

- CA\-01: Solo ADMIN puede desactivar cuentas.
- CA\-02: Los usuarios inactivos no pueden iniciar sesión.
- CA\-03: Las credenciales vigentes dejan de permitir operaciones protegidas conforme a la política de revocación.
- CA\-04: Se conserva el histórico del usuario.
- CA\-05: Se audita el cambio de estado.

---

## HU\-39. Cerrar sesión

**Prioridad:** P1

**Caso de uso:** CU\-48

**Requisito:** RF\-10.08

**Historia de usuario**

Como usuario autenticado, quiero cerrar mi sesión, para impedir que otras personas utilicen mis credenciales de acceso.

### Criterios de aceptación

- CA\-01: El usuario puede cerrar sesión.
- CA\-02: Se invalidan las credenciales revocables correspondientes.
- CA\-03: La aplicación elimina las credenciales almacenadas en el cliente.
- CA\-04: No se permite reutilizar una sesión revocada.
- CA\-05: El cierre de sesión no modifica datos bancarios.

---

## HU\-40. Proteger endpoints

**Prioridad:** P0

**Casos de uso:** CU\-43 y CU\-50

**Requisitos:** RF\-10.09 y RF\-10.11

**Historia de usuario**

Como administrador, quiero que todos los endpoints protegidos comprueben la autenticación y autorización, para impedir accesos indebidos a la información financiera.

### Criterios de aceptación

- CA\-01: Las peticiones sin autenticación reciben HTTP 401.
- CA\-02: Las peticiones sin permisos reciben HTTP 403.
- CA\-03: Se comprueba el acceso al recurso solicitado.
- CA\-04: No se permite consultar recursos fuera del ámbito autorizado.
- CA\-05: Los endpoints públicos están identificados explícitamente.
- CA\-06: Los accesos rechazados no producen modificaciones.

---

## HU\-41. Proteger datos sensibles

**Prioridad:** P0

**Requisito:** RF\-10.10

**Historia de usuario**

Como administrador, quiero que LoanManager proteja las credenciales y los datos personales y financieros, para evitar su exposición no autorizada.

### Criterios de aceptación

- CA\-01: Los DTO no exponen contraseñas.
- CA\-02: Los logs no contienen tokens.
- CA\-03: Los errores no revelan información interna.
- CA\-04: Las comunicaciones desplegadas utilizan HTTPS.
- CA\-05: Se aplica minimización de datos en las respuestas.
- CA\-06: Los secretos no están incluidos en el repositorio.

---

## HU\-42. Registrar eventos de seguridad

**Prioridad:** P1

**Caso de uso:** CU\-51

**Requisito:** RF\-10.13

**Historia de usuario**

Como administrador, quiero consultar los eventos relevantes de autenticación y autorización, para detectar accesos rechazados y modificaciones de permisos.

### Criterios de aceptación

- CA\-01: Se registran los intentos de autenticación fallidos.
- CA\-02: Se registran los cambios de roles.
- CA\-03: Se registran los bloqueos de cuentas.
- CA\-04: Los eventos identifican fecha y resultado.
- CA\-05: No se almacenan credenciales.
- CA\-06: La consulta de eventos está restringida.

---

## HU\-43. Recuperar acceso

**Prioridad:** P2

**Caso de uso:** CU\-52

**Historia de usuario**

Como usuario, quiero recuperar el acceso a mi cuenta mediante un procedimiento seguro, para poder utilizar LoanManager si olvido mi contraseña.

### Criterios de aceptación

- CA\-01: El procedimiento no revela si una cuenta existe.
- CA\-02: Los enlaces o códigos de recuperación son temporales.
- CA\-03: Los códigos son de un solo uso.
- CA\-04: Se invalidan después de utilizarse.
- CA\-05: Se registra el restablecimiento sin almacenar secretos.

---

## HU\-44. Autenticación multifactor

**Prioridad:** P2

**Caso de uso:** CU\-53

**Historia de usuario**

Como usuario, quiero disponer de un segundo factor de autenticación, para reforzar la protección de mi cuenta.

### Criterios de aceptación

- CA\-01: Se permite configurar un segundo factor.
- CA\-02: Se valida durante la autenticación cuando es obligatorio.
- CA\-03: Los códigos temporales no pueden reutilizarse.
- CA\-04: Existen procedimientos seguros de recuperación.
- CA\-05: Los administradores pueden estar sujetos a una política MFA obligatoria.

---

# 6\. Modelo de datos recomendado

Tu arquitectura ya contempla las tablas `usuarios`, `roles` y `usuarios_roles`.

Mantendría ese modelo y añadiría únicamente las estructuras necesarias para gestionar las credenciales y sesiones.

## 6.1. Entidad Usuario

| Campo | Tipo | Descripción |
| --- | --- | --- |
| id | UUID | Identificador |
| nombreUsuario | VARCHAR | Identificador de acceso |
| email | VARCHAR | Correo electrónico |
| passwordHash | VARCHAR | Hash de contraseña |
| estado | VARCHAR | Estado de la cuenta |
| fechaCreacion | TIMESTAMPTZ | Fecha de creación |
| fechaActualizacion | TIMESTAMPTZ | Última modificación |
| ultimoAcceso | TIMESTAMPTZ | Último acceso correcto |
| intentosFallidos | INTEGER | Contador de intentos |
| bloqueadoHasta | TIMESTAMPTZ | Fin del bloqueo temporal |
| version | BIGINT | Control de concurrencia |

La entidad `Usuario` puede compartir los campos de auditoría técnica que ya utilizas en otras entidades.

## 6.2. Entidad Rol

| Campo | Tipo | Descripción |
| --- | --- | --- |
| id | UUID | Identificador |
| nombre | VARCHAR | ADMIN, GESTOR, CONSULTA |
| descripcion | VARCHAR | Descripción funcional |

## 6.3. Entidad UsuarioRol

| Campo | Tipo | Descripción |
| --- | --- | --- |
| usuarioId | UUID | Usuario |
| rolId | UUID | Rol |

La combinación `usuarioId + rolId` deberá ser única.

## 6.4. Entidad SesionUsuario

**Recomendada para gestionar sesiones y revocaciones.**

| Campo | Tipo | Descripción |
| --- | --- | --- |
| id | UUID | Identificador de sesión |
| usuarioId | UUID | Usuario |
| fechaCreacion | TIMESTAMPTZ | Inicio |
| fechaExpiracion | TIMESTAMPTZ | Expiración |
| fechaRevocacion | TIMESTAMPTZ | Revocación |
| estado | VARCHAR | ACTIVA, REVOCADA, EXPIRADA |
| tokenHash | VARCHAR | Hash del token de renovación, si existe |

No almacenaría tokens de acceso ni refresh tokens en texto plano.

---

# 7\. Endpoints REST de seguridad

Mantendría los endpoints ya definidos en Casos de uso / endpoints y añadiría los necesarios para completar el módulo.

| Método | Endpoint | Funcionalidad | Prioridad |
| --- | --- | --- | --- |
| POST | `/api/v1/auth/login` | Iniciar sesión | P0 |
| POST | `/api/v1/auth/logout` | Cerrar sesión | P1 |
| POST | `/api/v1/auth/refresh` | Renovar credenciales | P1 |
| GET | `/api/v1/usuarios/me` | Consultar perfil | P0 |
| POST | `/api/v1/usuarios` | Crear usuario | P0 |
| GET | `/api/v1/usuarios` | Listar usuarios | P1 |
| GET | `/api/v1/usuarios/{id}` | Consultar usuario | P1 |
| PATCH | `/api/v1/usuarios/{id}/roles` | Modificar roles | P1 |
| PATCH | `/api/v1/usuarios/{id}/estado` | Bloquear o desactivar | P1 |
| PATCH | `/api/v1/usuarios/me/contrasena` | Cambiar contraseña | P1 |
| POST | `/api/v1/auth/recuperacion` | Solicitar recuperación | P2 |
| POST | `/api/v1/auth/restablecimiento` | Restablecer contraseña | P2 |

**Consideración:** `/auth/refresh` solo será necesario si eliges un mecanismo con refresh tokens.

No necesitas implementar simultáneamente sesiones tradicionales, JWT y OAuth2/OIDC. Es preferible elegir una estrategia coherente.

---

# 8\. Arquitectura técnica recomendada

Mantendría la separación entre los módulos `usuario`, `seguridad` y `auditoria`.

## 8.1. Módulo usuario

Responsable de gestionar las cuentas y sus roles.

**Dominio**

- `Usuario`
- `Rol`
- `EstadoUsuario`
- `RepositorioUsuario`

**Aplicación**

- `CrearUsuarioCasoUso`
- `ConsultarUsuarioCasoUso`
- `ModificarRolesCasoUso`
- `CambiarContrasenaCasoUso`
- `DesactivarUsuarioCasoUso`

**Infraestructura**

- `EntidadUsuarioJpa`
- `EntidadRolJpa`
- `RepositorioUsuarioJpa`
- `AdaptadorRepositorioUsuario`

**API**

- `ControladorUsuario`
- `PeticionCrearUsuario`
- `PeticionModificarRoles`
- `RespuestaUsuario`

## 8.2. Módulo seguridad

Responsable de la autenticación, las sesiones y el control de acceso.

Componentes recomendados:

- `ConfiguracionSeguridad`
- `ServicioAutenticacion`
- `ServicioJwt`
- `ServicioAutorizacion`
- `ServicioUsuarioAutenticado`
- `ManejadorAutenticacionFallida`
- `ManejadorAccesoDenegado`

### Responsabilidades de Spring Security

Utilizaría:

- `SecurityFilterChain`: configuración de seguridad HTTP.
- `PasswordEncoder`: almacenamiento seguro de contraseñas.
- `AuthenticationManager`: autenticación.
- `UserDetailsService`: integración con usuarios de PostgreSQL.
- `@PreAuthorize`: autorización en métodos.
- Soporte OAuth2 Resource Server: validación de JWT cuando corresponda.

**Recomendación:** no implementaría manualmente la criptografía de JWT ni sus validaciones si puedes utilizar componentes mantenidos de Spring Security.

---

# 9\. Seguridad de la API y de React

Cuando incorpores React, la seguridad deberá mantenerse en ambos lados.

## Backend

Spring Boot será responsable de:

- Validar credenciales.
- Verificar tokens.
- Autorizar operaciones.
- Validar entradas.
- Controlar el acceso a recursos.
- Proteger datos sensibles.
- Registrar eventos de seguridad.

## Frontend

React será responsable de:

- Mostrar el formulario de autenticación.
- Mantener el estado de sesión.
- Mostrar las funcionalidades autorizadas.
- Gestionar expiraciones.
- Cerrar sesión.
- Evitar exponer credenciales.

### Almacenamiento de tokens

Para una aplicación con React, recomendaría una de estas alternativas:

**Opción A. Sesión con cookie segura**

- Cookie `HttpOnly`.
- Atributo `Secure`.
- Política `SameSite` adecuada.
- Protección CSRF.

**Opción B. OAuth2/OIDC con Authorization Code \+ PKCE**

- Proveedor de identidad.
- Tokens de acceso de corta duración.
- Validación en Spring Security.
- Gestión segura de renovación y revocación.

Para tu proyecto personal puedes empezar con autenticación local y evolucionar posteriormente hacia OIDC.

Evitaría guardar tokens sensibles persistentes en `localStorage`.

---

# 10\. Requisitos técnicos de seguridad

Además de los requisitos funcionales, definiría los siguientes controles técnicos.

| ID | Requisito técnico | Prioridad |
| --- | --- | --- |
| RT\-SEG\-01 | Contraseñas con Argon2id o bcrypt | P0 |
| RT\-SEG\-02 | Autenticación obligatoria por defecto | P0 |
| RT\-SEG\-03 | Autorización en backend | P0 |
| RT\-SEG\-04 | Validación de firma y expiración JWT | P0 |
| RT\-SEG\-05 | Consultas SQL parametrizadas | P0 |
| RT\-SEG\-06 | Validación de DTO | P0 |
| RT\-SEG\-07 | Control de acceso por recurso | P0 |
| RT\-SEG\-08 | CORS restrictivo | P0 |
| RT\-SEG\-09 | Protección CSRF según autenticación | P0 |
| RT\-SEG\-10 | Gestión segura de errores | P0 |
| RT\-SEG\-11 | HTTPS en despliegues | P0 |
| RT\-SEG\-12 | Limitación de intentos y peticiones | P1 |
| RT\-SEG\-13 | Revocación de sesiones | P1 |
| RT\-SEG\-14 | Auditoría de seguridad | P1 |
| RT\-SEG\-15 | Gestión externa de secretos | P1 |
| RT\-SEG\-16 | Análisis de dependencias | P1 |
| RT\-SEG\-17 | Escaneo de imágenes Docker | P2 |
| RT\-SEG\-18 | Autenticación multifactor | P2 |
| RT\-SEG\-19 | Escaneo de infraestructura Cloud | P2 |

Las herramientas de análisis de dependencias, secretos, imágenes y Terraform ya están contempladas en el roadmap de seguridad y DevSecOps de LoanManager.

---

# 11\. Casos de prueba de seguridad

| ID | Escenario | Resultado esperado |
| --- | --- | --- |
| CP\-SEG\-01 | Login correcto | Sesión válida |
| CP\-SEG\-02 | Contraseña incorrecta | HTTP 401 |
| CP\-SEG\-03 | Usuario inactivo | Acceso rechazado |
| CP\-SEG\-04 | Token expirado | HTTP 401 |
| CP\-SEG\-05 | Token manipulado | HTTP 401 |
| CP\-SEG\-06 | CONSULTA intenta registrar pago | HTTP 403 |
| CP\-SEG\-07 | GESTOR intenta asignar roles | HTTP 403 |
| CP\-SEG\-08 | ADMIN modifica roles | Modificación correcta |
| CP\-SEG\-09 | Petición sin autenticación | HTTP 401 |
| CP\-SEG\-10 | Usuario consulta recurso no autorizado | Acceso denegado |
| CP\-SEG\-11 | Cambio de contraseña válido | Contraseña actualizada |
| CP\-SEG\-12 | Uso de contraseña anterior | Autenticación rechazada |
| CP\-SEG\-13 | Usuario desactivado intenta acceder | Acceso rechazado |
| CP\-SEG\-14 | Sesión revocada | Acceso rechazado |
| CP\-SEG\-15 | Intentos de login excesivos | Protección aplicada |
| CP\-SEG\-16 | Datos inválidos | HTTP 400 |
| CP\-SEG\-17 | Petición SQL maliciosa | Sin ejecución de SQL inyectado |
| CP\-SEG\-18 | Acceso a datos personales | Solo campos autorizados |
| CP\-SEG\-19 | Cambio de roles | Evento auditado |
| CP\-SEG\-20 | Error interno | Sin exposición de información sensible |

Estas pruebas deberían automatizarse con JUnit, Spring Security Test y pruebas de integración con Testcontainers.

---

# 12\. Orden de implementación recomendado

No intentaría construir toda la seguridad al mismo tiempo.

La dividiría en tres fases.

## Fase 1. Seguridad básica del backend

**Prioridad P0**

1. Crear entidades `Usuario`, `Rol` y `UsuarioRol`.
2. Crear migraciones Flyway.
3. Configurar `PasswordEncoder`.
4. Implementar creación administrativa de usuarios.
5. Implementar autenticación.
6. Configurar Spring Security.
7. Incorporar JWT o sesiones seguras.
8. Proteger los endpoints.
9. Aplicar roles.
10. Implementar pruebas de autenticación y autorización.

**Resultado esperado:** LoanManager identifica a sus usuarios y controla qué operaciones pueden ejecutar.

## Fase 2. Seguridad operativa

**Prioridad P1**

1. Gestión de roles.
2. Cambio de contraseña.
3. Bloqueo y desactivación.
4. Gestión de sesiones.
5. Renovación y revocación.
6. Limitación de intentos.
7. Auditoría de seguridad.
8. Protección de datos personales.
9. Integración con React.

**Resultado esperado:** LoanManager dispone de una gestión de usuarios y sesiones adecuada para una aplicación multiusuario.

## Fase 3. Seguridad avanzada y DevSecOps

**Prioridad P2**

1. Autenticación multifactor.
2. Recuperación segura de cuentas.
3. Integración OAuth2/OIDC.
4. Gestión centralizada de secretos.
5. Escaneo de dependencias.
6. Análisis estático de código.
7. Escaneo de contenedores.
8. Seguridad de Kubernetes.
9. Controles de infraestructura Cloud.
10. Monitorización y alertas de seguridad.

**Resultado esperado:** LoanManager evoluciona hacia una aplicación preparada para desplegarse y operarse con controles de seguridad automatizados.

---

# 13\. Definition of Done

Consideraría completado el módulo básico de seguridad cuando:

- Los usuarios están persistidos en PostgreSQL.
- Las contraseñas se almacenan mediante hashes seguros.
- Existe autenticación funcional.
- Los tokens o sesiones se validan correctamente.
- Los endpoints están protegidos por defecto.
- Los roles ADMIN, GESTOR y CONSULTA funcionan.
- Se comprueban permisos en el backend.
- Se valida el acceso a recursos concretos.
- Los usuarios inactivos no pueden acceder.
- No se exponen credenciales en respuestas ni logs.
- Las peticiones inválidas se rechazan.
- Los errores HTTP son coherentes.
- Existen pruebas unitarias y de integración.
- La API está documentada mediante OpenAPI.
- Los controles de seguridad P0 están verificados.

---

# 14\. Mi recomendación para LoanManager

Alejandro, distinguiría claramente **tres niveles de seguridad**.

### Nivel 1. Seguridad de acceso

Es la primera parte que implementaría.

Incluye:

- Usuarios.
- Contraseñas.
- Autenticación.
- JWT o sesiones.
- Roles.
- Permisos.

### Nivel 2. Seguridad de negocio

Es especialmente importante en una aplicación bancaria.

Incluye:

- Control de acceso a clientes y préstamos.
- Restricción de operaciones económicas.
- Protección de cambios contractuales.
- Control de permisos administrativos.
- Prevención de modificaciones no autorizadas.
- Auditoría de operaciones sensibles.

### Nivel 3. Seguridad de infraestructura

La incorporaría progresivamente al desplegar la aplicación.

Incluye:

- HTTPS.
- Gestión de secretos.
- Seguridad de Docker.
- Seguridad de PostgreSQL.
- Seguridad de Kubernetes.
- Escaneo de vulnerabilidades.
- Controles DevSecOps.

## Decisión arquitectónica importante

**No mezclaría la gestión de usuarios con la implementación técnica de seguridad.**

Mantendría:

- `usuario`: gestiona usuarios, estados y roles.
- `seguridad`: autentica y autoriza las operaciones.
- `auditoria`: registra los eventos relevantes.

De esta manera, el módulo de seguridad será transversal y podrá proteger los casos de uso de clientes, préstamos, cuotas y pagos sin introducir lógica de autenticación dentro de cada entidad de dominio.

**Mi recomendación final:** comienza implementando `Usuario`, `Rol`, `PasswordEncoder`, autenticación y autorización con Spring Security. Después añade la gestión de sesiones, los controles avanzados y la integración con auditoría.

Así mantendrás una evolución coherente con la arquitectura de LoanManager y podrás incorporar estas funcionalidades directamente a tu backlog de desarrollo.

La propuesta amplía el RF\-10 existente, continúa la numeración de casos e historias después de auditoría y separa los controles imprescindibles de las mejoras avanzadas, para que puedas implementarla progresivamente sin añadir complejidad innecesaria.

