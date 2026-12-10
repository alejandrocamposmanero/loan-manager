# LoanManager: Requisitos funcionales, casos de uso e historias de usuario de auditoría

Alejandro, teniendo en cuenta la arquitectura que hemos definido para **LoanManager**, te propongo ampliar el módulo de auditoría para que permita reconstruir quién ha realizado una operación, cuándo, sobre qué entidad y qué información ha cambiado.

La propuesta amplía el requisito **RF\-11: Auditoría y trazabilidad**, así como el caso de uso **CU\-23: Consultar auditoría** y la historia **HU\-15: Consultar auditoría y movimientos**, que ya aparecen en tu documentación.

Hay una consideración importante: **tus entidades ya disponen de** `@Version`**,** `fechaCreacion` **y** `fechaActualizacion`**, pero estos campos no constituyen por sí solos un sistema completo de auditoría.**

---

# 1\. Objetivo funcional

El módulo de auditoría de LoanManager deberá permitir registrar, conservar y consultar el histórico de las operaciones relevantes realizadas sobre las entidades del sistema.

Su finalidad será garantizar la trazabilidad de los cambios y facilitar la reconstrucción de las operaciones realizadas durante el ciclo de vida de clientes, préstamos, cuotas y pagos.

La auditoría deberá responder a cinco preguntas:

1. **¿Qué ocurrió?** Operación realizada.
2. **¿Quién lo hizo?** Usuario o proceso responsable.
3. **¿Cuándo ocurrió?** Fecha y hora de la operación.
4. **¿Sobre qué entidad?** Registro afectado.
5. **¿Qué cambió?** Valores anteriores y posteriores.

## 1.1. Diferencia entre los mecanismos existentes

| Mecanismo | Funcionalidad | Limitación |
| --- | --- | --- |
| `fechaCreacion` | Identifica cuándo se creó una entidad. | No identifica modificaciones posteriores. |
| `fechaActualizacion` | Identifica la última actualización. | No conserva las actualizaciones anteriores. |
| `@Version` | Controla la concurrencia mediante bloqueo optimista. | No almacena el contenido de las versiones anteriores. |
| `EventoAuditoria` | Conserva el histórico de operaciones. | Requiere implementar un registro independiente. |

**Conclusión:** mantendría los tres campos existentes y añadiría un registro independiente de eventos de auditoría.

---

# 2\. Requisitos funcionales de auditoría

Los siguientes requisitos desarrollan el RF\-11 existente.

## RF\-11.01. Registro automático de creación

**Prioridad: P0**

El sistema deberá registrar automáticamente un evento de auditoría cuando se cree una entidad persistente relevante.

**Reglas funcionales:**

- Registrar el tipo de entidad creada.
- Identificar el registro mediante su UUID.
- Registrar la fecha y hora.
- Identificar al usuario o proceso responsable.
- Registrar los valores iniciales permitidos.
- Asociar la versión inicial de la entidad.

**Ejemplo:** al crear un cliente, se generará un evento `CREACION_CLIENTE`.

## RF\-11.02. Registro automático de modificaciones

**Prioridad: P0**

El sistema deberá registrar las modificaciones realizadas sobre los datos relevantes de las entidades.

**Reglas funcionales:**

- Identificar los campos modificados.
- Conservar el valor anterior y el nuevo.
- Registrar el usuario responsable.
- Registrar la fecha de modificación.
- Conservar la versión anterior y posterior.
- No generar eventos cuando no exista un cambio efectivo.

**Ejemplo:**

Un gestor modifica el teléfono de un cliente.

El sistema registrará:

- Entidad: CLIENTE.
- Operación: MODIFICACION.
- Campo: telefono.
- Valor anterior: 600123456.
- Valor nuevo: 600654321.
- Versión anterior: 2.
- Versión posterior: 3.

## RF\-11.03. Auditoría de cambios de estado

**Prioridad: P0**

El sistema deberá registrar las transiciones de estado relevantes.

Se auditarán especialmente:

- Activación y desactivación de clientes.
- Envío de solicitudes a aprobación.
- Aprobación y rechazo de préstamos.
- Formalización y activación.
- Cancelación y amortización.
- Cambios de estado de cuotas.
- Detección y regularización de impagos.

Cada evento deberá conservar el estado anterior y posterior.

## RF\-11.04. Auditoría de operaciones económicas

**Prioridad: P1**

El sistema deberá registrar los eventos asociados a operaciones que modifiquen la situación económica de un préstamo.

Entre ellas:

- Registro de pagos.
- Imputación de pagos.
- Modificación del capital pendiente.
- Amortizaciones anticipadas.
- Reversiones.
- Liquidaciones.
- Regeneración del plan de amortización.

Cada evento deberá vincularse con el movimiento económico que lo originó.

**Importante:** el evento de auditoría no sustituye al movimiento financiero. Ambos registros cumplen funciones diferentes.

## RF\-11.05. Consulta del histórico de auditoría

**Prioridad: P1**

Los usuarios autorizados podrán consultar el histórico de modificaciones de una entidad.

La consulta permitirá:

- Identificar todas las operaciones realizadas.
- Consultar su orden cronológico.
- Identificar al responsable.
- Visualizar los campos modificados.
- Consultar los valores anteriores y posteriores.
- Conocer las versiones afectadas.

## RF\-11.06. Filtrado de eventos

**Prioridad: P1**

El sistema permitirá buscar eventos mediante:

- Tipo de entidad.
- Identificador de entidad.
- Tipo de operación.
- Usuario responsable.
- Intervalo de fechas.
- Resultado de la operación.

Las consultas deberán incorporar paginación y ordenación.

## RF\-11.07. Integridad del histórico

**Prioridad: P0**

Los eventos de auditoría deberán conservarse de manera que no puedan ser modificados o eliminados mediante operaciones ordinarias.

**Reglas:**

- Los eventos confirmados serán de solo lectura.
- No se expondrán endpoints ordinarios de modificación o eliminación.
- Se restringirán los permisos de escritura.
- Las correcciones se registrarán mediante nuevos eventos.
- Se evitará almacenar contraseñas, tokens y datos sensibles innecesarios.

## RF\-11.08. Consistencia transaccional

**Prioridad: P0**

Los cambios de negocio y sus eventos de auditoría deberán registrarse de forma consistente.

Si falla una operación, no deberán persistirse parcialmente sus cambios ni un evento que indique incorrectamente que se completó.

Para los eventos de operaciones confirmadas, recomiendo utilizar la misma transacción de PostgreSQL.

## RF\-11.09. Control de concurrencia

**Prioridad: P0**

El sistema deberá utilizar el campo `@Version` para detectar modificaciones concurrentes.

Cuando se detecte un conflicto:

- Se rechazará la modificación.
- No se sobrescribirán los cambios confirmados por otro usuario.
- No se generará un evento de modificación correcta.
- Se devolverá un error HTTP 409.

## RF\-11.10. Auditoría de seguridad

**Prioridad: P2**

El sistema podrá registrar eventos de seguridad como:

- Inicio de sesión correcto.
- Intento de autenticación fallido.
- Cambio de contraseña.
- Modificación de roles.
- Desactivación de usuarios.
- Intentos de acceso no autorizado.

Estos eventos deberán registrarse sin almacenar credenciales.

---

# 3\. Casos de uso

Propongo ampliar el catálogo actual, que termina en CU\-30, con los siguientes casos de uso específicos de auditoría.

| ID | Caso de uso | Actor | Prioridad |
| --- | --- | --- | --- |
| CU\-31 | Registrar creación de entidad | Sistema | P0 |
| CU\-32 | Registrar modificación de entidad | Sistema | P0 |
| CU\-33 | Registrar cambio de estado | Sistema | P0 |
| CU\-34 | Registrar operación económica | Sistema | P1 |
| CU\-35 | Consultar auditoría de una entidad | Usuario autorizado | P1 |
| CU\-36 | Buscar y filtrar eventos de auditoría | Usuario autorizado | P1 |
| CU\-37 | Controlar modificaciones concurrentes | Sistema | P0 |
| CU\-38 | Garantizar integridad de eventos | Sistema | P0 |
| CU\-39 | Registrar eventos de seguridad | Sistema | P2 |

## CU\-32. Registrar modificación de entidad

**Actor principal:** Sistema.

**Objetivo:** conservar la trazabilidad de los cambios realizados sobre una entidad.

### Precondiciones

- La entidad existe.
- El usuario tiene permisos.
- La versión proporcionada corresponde con la versión vigente.
- Los datos cumplen las validaciones.

### Flujo principal

1. El usuario solicita modificar una entidad.
2. El sistema recupera el registro existente.
3. Comprueba las reglas de negocio y la versión.
4. Identifica los campos modificados.
5. Aplica los cambios.
6. Persiste la nueva versión.
7. Registra el evento de auditoría.
8. Confirma la transacción.
9. Devuelve la entidad actualizada.

### Flujos alternativos

**A1. Conflicto de concurrencia**

La versión no coincide con la vigente.

Resultado:

- HTTP 409.
- No se modifica la entidad.
- No se registra una modificación exitosa.

**A2. Error de persistencia**

No puede completarse la operación.

Resultado:

- Se revierte la transacción.
- No se conserva un evento de éxito.

**A3. Sin cambios efectivos**

Los datos recibidos coinciden con los existentes.

Resultado:

- No se genera un evento de modificación.
- No se incrementa intencionadamente la versión.

---

# 4\. Historias de usuario

Mantendría la numeración de tu backlog y comenzaría en **HU\-22**, puesto que la última historia definida es HU\-21.

## HU\-22. Auditar creación de entidades

**Prioridad:** P0

**Caso de uso:** CU\-31

**Historia:**

Como administrador de LoanManager, quiero que las creaciones de entidades queden registradas automáticamente, para conocer cuándo se incorporó cada registro y quién lo creó.

**Criterios de aceptación:**

- CA\-01: Toda creación confirmada de una entidad auditable genera un evento.
- CA\-02: El evento contiene el identificador de la entidad.
- CA\-03: Se registra la fecha de creación.
- CA\-04: Se identifica al usuario o proceso responsable.
- CA\-05: Se conserva la versión inicial.
- CA\-06: Si la creación se revierte, no permanece un evento de creación exitosa.

## HU\-23. Auditar modificaciones

**Prioridad:** P0

**Caso de uso:** CU\-32

**Historia:**

Como administrador, quiero conservar los cambios realizados sobre las entidades, para identificar qué información se modificó y poder reconstruir su evolución.

**Criterios de aceptación:**

- CA\-01: Se registra cada modificación efectiva confirmada.
- CA\-02: Se identifican los campos modificados.
- CA\-03: Se conserva el valor anterior y posterior de los campos auditables.
- CA\-04: Se registra el usuario responsable.
- CA\-05: Se conserva la versión anterior y posterior.
- CA\-06: Una actualización sin cambios no genera un evento.

## HU\-24. Auditar cambios de estado

**Prioridad:** P0

**Caso de uso:** CU\-33

**Historia:**

Como gestor bancario, quiero conocer todos los cambios de estado de un préstamo, para reconstruir las decisiones tomadas durante su ciclo de vida.

**Criterios de aceptación:**

- CA\-01: Cada transición válida confirmada genera un evento.
- CA\-02: Se conserva el estado anterior y posterior.
- CA\-03: Se registra la fecha y el usuario.
- CA\-04: Se vincula el evento al préstamo.
- CA\-05: Las transiciones rechazadas no se registran como realizadas.

## HU\-25. Auditar operaciones económicas

**Prioridad:** P1

**Caso de uso:** CU\-34

**Historia:**

Como gestor bancario, quiero consultar las operaciones económicas realizadas sobre un préstamo, para justificar la evolución de sus saldos y movimientos.

**Criterios de aceptación:**

- CA\-01: Cada pago confirmado queda auditado.
- CA\-02: Se identifica el préstamo afectado.
- CA\-03: Se conserva la referencia del movimiento.
- CA\-04: Se registra el importe y su naturaleza.
- CA\-05: Las reversiones mantienen la referencia al movimiento original.
- CA\-06: Los eventos permiten relacionar los cambios de capital pendiente con sus operaciones de origen.

## HU\-26. Consultar histórico de auditoría

**Prioridad:** P1

**Caso de uso:** CU\-35

**Historia:**

Como usuario autorizado, quiero consultar el histórico de auditoría de una entidad, para conocer todas las operaciones relevantes realizadas sobre ella.

**Criterios de aceptación:**

- CA\-01: Se pueden consultar los eventos de una entidad.
- CA\-02: Los eventos se presentan cronológicamente.
- CA\-03: Se identifica al responsable de cada operación.
- CA\-04: Se muestran los cambios permitidos por los permisos del usuario.
- CA\-05: Una entidad sin eventos devuelve una colección vacía.
- CA\-06: Los usuarios sin permisos reciben HTTP 403.

## HU\-27. Buscar eventos de auditoría

**Prioridad:** P1

**Caso de uso:** CU\-36

**Historia:**

Como administrador, quiero buscar eventos de auditoría mediante diferentes criterios, para localizar operaciones concretas sin revisar todo el histórico.

**Criterios de aceptación:**

- CA\-01: Se puede filtrar por tipo de entidad.
- CA\-02: Se puede filtrar por usuario.
- CA\-03: Se puede filtrar por fechas.
- CA\-04: Se puede filtrar por operación.
- CA\-05: Los filtros pueden combinarse.
- CA\-06: Los resultados están paginados.

## HU\-28. Controlar modificaciones concurrentes

**Prioridad:** P0

**Caso de uso:** CU\-37

**Historia:**

Como gestor bancario, quiero que el sistema detecte cuando otro usuario ha modificado un registro, para evitar sobrescribir información actualizada.

**Criterios de aceptación:**

- CA\-01: Las entidades utilizan `@Version`.
- CA\-02: Las modificaciones exitosas incrementan la versión según el mecanismo de persistencia.
- CA\-03: Las modificaciones con versiones obsoletas se rechazan.
- CA\-04: Se devuelve HTTP 409.
- CA\-05: Los datos confirmados permanecen intactos.
- CA\-06: No se genera un evento de modificación exitosa para una operación rechazada.

## HU\-29. Garantizar integridad del histórico

**Prioridad:** P0

**Caso de uso:** CU\-38

**Historia:**

Como administrador, quiero que los eventos de auditoría sean inmutables mediante las operaciones ordinarias de la aplicación, para conservar un histórico fiable.

**Criterios de aceptación:**

- CA\-01: No existen endpoints ordinarios para modificar eventos.
- CA\-02: No existen endpoints ordinarios para eliminarlos.
- CA\-03: Solo los componentes autorizados pueden registrar eventos.
- CA\-04: Los eventos no contienen contraseñas ni tokens.
- CA\-05: Los cambios de negocio y su auditoría se confirman de forma consistente.

## HU\-30. Auditar eventos de seguridad

**Prioridad:** P2

**Caso de uso:** CU\-39

**Historia:**

Como administrador, quiero consultar los eventos relevantes de autenticación y autorización, para identificar accesos y cambios de permisos.

**Criterios de aceptación:**

- CA\-01: Se registran los cambios de roles.
- CA\-02: Se registran los intentos de acceso rechazados definidos como auditables.
- CA\-03: Los eventos identifican fecha, resultado y responsable cuando se conoce.
- CA\-04: No se almacenan credenciales.
- CA\-05: La consulta está restringida a usuarios autorizados.

---

# 5\. Modelo de datos recomendado

Tu arquitectura ya contempla la tabla `eventos_auditoria` y componentes específicos de infraestructura para registrar y consultar eventos.

Mi recomendación es utilizar una única tabla de auditoría transversal.

## Entidad: EventoAuditoria

| Campo | Tipo recomendado | Descripción |
| --- | --- | --- |
| id | UUID | Identificador único del evento |
| tipoEntidad | VARCHAR | CLIENTE, PRESTAMO, CUOTA, PAGO... |
| entidadId | UUID | Identificador del registro afectado |
| tipoOperacion | VARCHAR | CREACION, MODIFICACION, CAMBIO\_ESTADO... |
| fechaEvento | TIMESTAMPTZ | Fecha y hora del evento |
| usuarioId | UUID | Usuario responsable, si existe |
| actor | VARCHAR | Identificador del usuario o proceso |
| versionAnterior | BIGINT | Versión anterior de la entidad |
| versionPosterior | BIGINT | Versión posterior |
| valoresAnteriores | JSONB | Valores anteriores auditables |
| valoresPosteriores | JSONB | Valores posteriores auditables |
| resultado | VARCHAR | CORRECTO |
| correlationId | UUID | Identificador de correlación |
| operacionId | UUID | Identificador de la operación de negocio |
| motivo | VARCHAR | Justificación, cuando corresponda |

**Consideración:** los eventos de operaciones fallidas, como intentos de acceso denegados, deberían gestionarse separadamente del histórico transaccional de modificaciones confirmadas.

## Ejemplo de evento

```Json
{
  "tipoEntidad": "PRESTAMO",
  "entidadId": "a6d7c2f1-9b11-4a33-9f65-20f24aef6c01",
  "tipoOperacion": "CAMBIO_ESTADO",
  "fechaEvento": "2026-12-03T10:30:00Z",
  "actor": "gestor01",
  "versionAnterior": 2,
  "versionPosterior": 3,
  "valoresAnteriores": {
    "estado": "PENDIENTE_APROBACION"
  },
  "valoresPosteriores": {
    "estado": "APROBADO"
  },
  "resultado": "CORRECTO"
}
```

Este modelo permite almacenar eventos de diferentes entidades sin crear una tabla de auditoría específica para cada una.

---

# 6\. Endpoints REST

Mantendría el endpoint existente de consulta de auditoría por préstamo y añadiría consultas transversales.

| Método | Endpoint | Funcionalidad |
| --- | --- | --- |
| GET | `/api/v1/prestamos/{id}/auditoria` | Consultar histórico de préstamo |
| GET | `/api/v1/clientes/{id}/auditoria` | Consultar histórico de cliente |
| GET | `/api/v1/pagos/{id}/auditoria` | Consultar histórico de pago |
| GET | `/api/v1/auditoria` | Buscar eventos |
| GET | `/api/v1/auditoria/{id}` | Consultar detalle de evento |

El endpoint de auditoría de préstamos ya estaba contemplado en tu especificación.

**No incorporaría endpoints POST, PUT, PATCH ni DELETE públicos para gestionar eventos de auditoría.**

La generación de eventos debería realizarse internamente desde los casos de uso.

---

# 7\. Arquitectura técnica recomendada

Mantendría el módulo `auditoria` dentro del monolito modular.

### Componentes principales

**Aplicación**

- `RegistrarEventoAuditoriaCasoUso`
- `ConsultarAuditoriaEntidadCasoUso`
- `BuscarEventosAuditoriaCasoUso`

**Dominio**

- `EventoAuditoria`
- `TipoOperacionAuditoria`
- `RepositorioAuditoria`

**Infraestructura**

- `EntidadEventoAuditoriaJpa`
- `RepositorioEventoAuditoriaJpa`
- `AdaptadorRegistroAuditoria`

**API**

- `ControladorAuditoria`
- `RespuestaEventoAuditoria`
- `FiltroAuditoria`

### ¿Cómo aprovecharía los campos existentes?

**1\.** `@Version`

Lo mantendría exclusivamente como mecanismo de control de concurrencia.

No lo utilizaría como identificador del evento de auditoría ni como sustituto del histórico.

**2\.** `fechaCreacion`

Se establecerá automáticamente al crear la entidad y permanecerá inalterada durante su vida.

**3\.** `fechaActualizacion`

Se actualizará cuando exista una modificación persistente relevante.

**4\.** `EventoAuditoria`

Almacenará la información histórica que los campos anteriores no conservan.

Para automatizar los campos temporales puedes utilizar Spring Data JPA Auditing con `@CreatedDate` y `@LastModifiedDate`.

Para capturar cambios históricos puedes valorar Hibernate Envers. Sin embargo, para LoanManager **priorizaría eventos de auditoría explícitos desde los casos de uso**, porque permiten registrar también el significado funcional de las operaciones, no solamente los cambios de columnas.

---

# 8\. Reglas técnicas que considero imprescindibles

### RT\-AUD\-01. No confundir versión técnica y versión funcional

El campo `@Version` representa una versión técnica para concurrencia.

No debe confundirse con las versiones del plan de amortización.

Por ejemplo:

- `Prestamo.version = 5`: versión técnica del registro.
- `PlanAmortizacion.numeroVersion = 2`: segundo calendario contractual.

Son conceptos diferentes.

### RT\-AUD\-02. No auditar todas las lecturas

Inicialmente registraría las modificaciones y operaciones relevantes.

No generaría un evento cada vez que alguien consulta un cliente o préstamo.

La auditoría de accesos a información sensible puede incorporarse posteriormente.

### RT\-AUD\-03. No registrar datos sensibles indiscriminadamente

No guardaría automáticamente toda la entidad serializada en JSON.

Es preferible definir qué campos pueden auditarse y cuáles deben excluirse o enmascararse.

### RT\-AUD\-04. Mantener la transaccionalidad

Un pago puede modificar simultáneamente:

- Pago.
- Asignaciones.
- Cuotas.
- Capital pendiente del préstamo.

Todos esos cambios deben confirmarse conjuntamente con la auditoría de la operación.

### RT\-AUD\-05. Evitar eventos duplicados

Una única operación de negocio puede modificar varias entidades.

Recomiendo distinguir entre:

- **Operación de negocio:** registrar un pago.
- **Cambios técnicos:** actualizar préstamo y cuotas.

Puedes registrar un evento principal de negocio y vincularle los cambios detallados mediante `operacionId`.

Así evitas confundir varias actualizaciones técnicas con varias operaciones económicas independientes.

---

# 9\. Orden de implementación recomendado

Para tu proyecto seguiría este orden:

| Fase | Funcionalidad | Prioridad |
| --- | --- | --- |
| 1 | Configurar fechas automáticas y `@Version` | P0 |
| 2 | Crear `EventoAuditoria` y su tabla | P0 |
| 3 | Registrar creaciones de entidades | P0 |
| 4 | Registrar modificaciones y cambios de estado | P0 |
| 5 | Incorporar control de concurrencia y pruebas | P0 |
| 6 | Garantizar integridad y transaccionalidad | P0 |
| 7 | Auditar pagos y operaciones económicas | P1 |
| 8 | Implementar consultas y filtros | P1 |
| 9 | Incorporar consulta desde React | P1 |
| 10 | Auditar eventos de seguridad | P2 |

## Mi recomendación final

Para LoanManager implementaría **dos niveles complementarios de auditoría**:

**Nivel 1. Auditoría técnica de entidades**

- Fecha de creación.
- Fecha de actualización.
- Versión.
- Usuario responsable, cuando esté disponible.

**Nivel 2. Auditoría funcional de operaciones**

- Qué operación se realizó.
- Quién la ejecutó.
- Cuándo ocurrió.
- Qué entidad afectó.
- Qué valores cambiaron.
- Qué versiones participaron.
- Qué movimiento económico la originó.

Con esta separación tendrás un sistema que no solo controla las modificaciones concurrentes, sino que también permite reconstruir la evolución contractual y económica de los préstamos.

**La decisión arquitectónica más importante es no utilizar** `@Version` **como histórico de auditoría.** Mantén ese campo para concurrencia y utiliza `EventoAuditoria` para conservar la trazabilidad.

He mantenido la estructura de requisitos, casos de uso, historias y criterios de aceptación de tu documentación, ampliándola con reglas específicas de versionado, integridad y transaccionalidad para que puedas incorporarla directamente al backlog de LoanManager.

