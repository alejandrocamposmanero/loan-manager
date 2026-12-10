# Convención de logging de LoanManager

**Propuesta de estándar técnico \| Java 21 \+ Spring Boot 3 \+ SLF4J \+ Logback \+ MDC**

Alejandro, ahora que tienes funcionando los logs y el `correlationId`, te propongo establecer una **convención única para todo LoanManager**, de forma que cualquier mensaje sea consistente, fácil de interpretar y útil para diagnosticar problemas.

La propuesta está adaptada a tu arquitectura modular en español y a los módulos de clientes, préstamos, cuotas, pagos, impagos, seguridad y auditoría definidos en Arquitectura Inicial y Requisitos Funcionales de Loan Manager.

El objetivo es responder siempre a cuatro preguntas:

1. **¿Qué operación se estaba realizando?**
2. **¿Qué ha ocurrido?**
3. **¿Sobre qué entidad ha ocurrido?**
4. **¿Cómo puedo localizar el resto de información relacionada?**

---

# 1\. Niveles de logging

LoanManager utilizará los cinco niveles estándar de SLF4J.

## TRACE: seguimiento interno detallado

**Cuándo utilizarlo:**

Para registrar detalles de muy bajo nivel durante el diagnóstico de problemas complejos.

Ejemplos:

- Pasos intermedios de un cálculo financiero.
- Aplicación individual de reglas de amortización.
- Iteraciones de algoritmos.
- Detalles técnicos de procesamiento.

**Patrón:**

```PlainText
[Acción interna]. [Contexto técnico]
```

**Ejemplo:**

```Java
log.trace(
    "Calculando intereses de cuota. numeroCuota={}",
    numeroCuota
);
```

**Reglas:**

- Desactivado por defecto.
- Utilizar únicamente para diagnósticos específicos.
- Evitar registrar datos sensibles.
- No registrar cada iteración si genera un volumen excesivo.

**Recomendación:** no lo utilizaría inicialmente en LoanManager.

---

## DEBUG: seguimiento del procesamiento

**Cuándo utilizarlo:**

Cuando necesitas conocer los pasos que está ejecutando la aplicación para completar una operación.

Ejemplos:

- Inicio de un caso de uso.
- Comprobaciones de existencia.
- Validaciones de negocio.
- Consultas técnicas relevantes.
- Preparación de cálculos.
- Finalización de simulaciones.

**Patrón:**

```PlainText
[Acción en curso]. [Identificadores y parámetros relevantes]
```

**Ejemplos:**

```Java
log.debug(
    "Iniciando creación de cliente"
);
```

```Java
log.debug(
    "Comprobando existencia de préstamo. prestamoId={}",
    prestamoId
);
```

```Java
log.debug(
    "Calculando plan de amortización. plazoMeses={} sistema={}",
    plazoMeses,
    sistemaAmortizacion
);
```

**Reglas:**

- Activado en desarrollo.
- Desactivado normalmente en producción.
- Registrar información que ayude a entender el procesamiento.
- No registrar operaciones triviales sin valor diagnóstico.

---

## INFO: operaciones relevantes completadas

**Cuándo utilizarlo:**

Cuando ocurre un acontecimiento relevante durante el funcionamiento normal de LoanManager.

Ejemplos:

- Cliente creado.
- Préstamo aprobado.
- Préstamo activado.
- Pago registrado.
- Préstamo cancelado.
- Proceso automático finalizado.

**Patrón:**

```PlainText
[Entidad] [acción completada]. [Identificadores] [Resultado relevante]
```

**Ejemplos:**

```Java
log.info(
    "Cliente creado correctamente. clienteId={}",
    clienteId
);
```

```Java
log.info(
    "Préstamo aprobado. prestamoId={} estado={}",
    prestamoId,
    estado
);
```

```Java
log.info(
    "Pago registrado correctamente. pagoId={} prestamoId={}",
    pagoId,
    prestamoId
);
```

**Reglas:**

- Activado en todos los entornos.
- Registrar operaciones importantes, no cada método ejecutado.
- Incluir identificadores cuando estén disponibles.
- Evitar registrar repetidamente el mismo acontecimiento.

**Importante:** para operaciones transaccionales, un log de éxito definitivo debe emitirse después de confirmar la transacción. Si se registra antes, podría aparecer un éxito aunque posteriormente se produzca un rollback.

---

## WARN: situaciones anómalas o rechazos esperados

**Cuándo utilizarlo:**

Cuando ocurre una situación inesperada o relevante que no necesariamente representa un fallo técnico de la aplicación.

Ejemplos:

- Documento de cliente duplicado.
- Intento de desactivar un cliente con préstamos activos.
- Transición de estado inválida.
- Conflicto de concurrencia.
- Reutilización incorrecta de una clave de idempotencia.
- Acceso no autorizado relevante.

**Patrón:**

```PlainText
[Operación] rechazada. [Identificadores] motivo=[CODIGO]
```

**Ejemplos:**

```Java
log.warn(
    "Creación de cliente rechazada. motivo=DOCUMENTO_DUPLICADO"
);
```

```Java
log.warn(
    "Activación de préstamo rechazada. prestamoId={} motivo=ESTADO_INVALIDO",
    prestamoId
);
```

```Java
log.warn(
    "Modificación de préstamo rechazada. prestamoId={} motivo=CONFLICTO_CONCURRENCIA",
    prestamoId
);
```

**Reglas:**

- Activado en todos los entornos.
- Utilizar códigos de motivo estables.
- No registrar necesariamente el stack trace de excepciones de negocio.
- Evitar generar alertas por situaciones habituales.

**Matiz:** un cliente inexistente o una validación incorrecta no siempre justifican un `WARN`. Si son situaciones frecuentes y esperadas, puede ser más adecuado `DEBUG`.

---

## ERROR: fallos técnicos

**Cuándo utilizarlo:**

Cuando un fallo técnico impide completar una operación o compromete el funcionamiento de la aplicación.

Ejemplos:

- PostgreSQL no disponible.
- Error inesperado de persistencia.
- Fallo interno no controlado.
- Error al ejecutar un proceso programado.
- Fallo inesperado en una integración.

**Patrón:**

```PlainText
Error al [operación]. [Identificadores] codigo=[CODIGO_ERROR]
```

**Ejemplos:**

```Java
log.error(
    "Error al registrar pago. prestamoId={} codigo=ERROR_PERSISTENCIA",
    prestamoId,
    ex
);
```

```Java
log.error(
    "Error inesperado al procesar petición. codigo=ERROR_INTERNO",
    ex
);
```

**Reglas:**

- Activado siempre.
- Registrar el stack trace cuando sea útil para diagnosticar el fallo.
- No exponer información técnica en las respuestas HTTP.
- Evitar registrar varias veces la misma excepción.

---

# 2\. Resumen de niveles

Esta sería la política oficial que establecería:

| Nivel | Finalidad | Producción | Stack trace |
| --- | --- | --- | --- |
| TRACE | Detalles internos de ejecución | Desactivado | No normalmente |
| DEBUG | Seguimiento del procesamiento | Desactivado normalmente | Solo diagnóstico |
| INFO | Operaciones relevantes | Activado | No |
| WARN | Anomalías y rechazos relevantes | Activado | Normalmente no |
| ERROR | Fallos técnicos | Activado | Cuando corresponda |

**Regla fundamental:**

> El nivel de un log debe depender de la gravedad y utilidad del acontecimiento, no simplemente de que se haya lanzado una excepción.

---

# 3\. Convención de formato de mensajes

Te propongo utilizar una estructura común para toda la aplicación.

## 3.1. Estructura general

```PlainText
[Descripción del acontecimiento]. campo1=valor1 campo2=valor2
```

### Ejemplo

```PlainText
Préstamo activado correctamente. prestamoId=123 estado=ACTIVO

```

Dividimos el mensaje en dos partes:

**Parte 1. Descripción funcional**

```PlainText
Préstamo activado correctamente.
```

Debe ser:

- Breve.
- Clara.
- En español.
- Comprensible sin conocer el código.

**Parte 2. Contexto técnico**

```PlainText
prestamoId=123 estado=ACTIVO
```

Debe contener los datos necesarios para identificar y diagnosticar la operación.

## 3.2. Reglas de nomenclatura

Establecería estas convenciones:

| Elemento | Convención | Ejemplo |
| --- | --- | --- |
| Idioma | Español | `Préstamo creado` |
| Descripción | Frase breve | `Pago registrado correctamente` |
| Campos | camelCase | `prestamoId` |
| Identificadores | Nombre de entidad \+ Id | `clienteId` |
| Estados | Mayúsculas | `estado=ACTIVO` |
| Motivos | MAYÚSCULAS\_CON\_GUIONES | `motivo=CLIENTE_INACTIVO` |
| Códigos de error | Código funcional estable | `codigo=PRESTAMO_NO_ENCONTRADO` |
| Separador | Espacio | `clienteId=123 estado=ACTIVO` |
| Datos ausentes | Omitir si no aportan información | No escribir `clienteId=null` innecesariamente |

También recomiendo mantener exactamente los mismos nombres de campos en todos los módulos.

Por ejemplo, utilizar siempre:

```PlainText
prestamoId
```

Y evitar mezclar:

```PlainText
idPrestamo
loanId
prestamo_id
```

---

# 4\. Formato completo de los registros

El formato del mensaje no debe confundirse con el formato completo del log.

El mensaje lo escribe el desarrollador.

La fecha, el nivel, el `correlationId` y la clase los añade Logback.

## Configuración recomendada

En `application.yml`:

```Yaml
logging:
  level:
    root: INFO
    "com.alejandro.gestorprestamos": INFO
    "org.springframework": WARN
    "org.hibernate": WARN
  pattern:
    console: "%d{yyyy-MM-dd'T'HH:mm:ss.SSSXXX} %-5level [correlationId=%X{correlationId:-SIN_CORRELACION}] %logger{36} - %msg%n"
    file: "%d{yyyy-MM-dd'T'HH:mm:ss.SSSXXX} %-5level [correlationId=%X{correlationId:-SIN_CORRELACION}] %logger{36} - %msg%n"

```

### Ejemplo de resultado

```PlainText
2026-12-10T13:30:00.125+01:00 INFO  [correlationId=abc-123] CrearClienteCasoUso - Cliente creado correctamente. clienteId=123
```

En desarrollo puedes establecer:

```Yaml
logging:
  level:
    "com.alejandro.gestorprestamos": DEBUG
```

**El** `correlationId` **nunca debería añadirse manualmente al mensaje**, porque ya lo incorpora Logback mediante MDC.

Esta configuración aprovecha el sistema que has implementado y documentado en Excepciones propias en Loan Manager.

---

# 5\. Patrones de mensajes según el acontecimiento

Además de los niveles, establecería patrones reutilizables.

## Patrón A. Inicio de operación

**Nivel:** DEBUG

```PlainText
Iniciando [operación]. [contexto]
```

Ejemplos:

```Java
log.debug("Iniciando creación de cliente");
```

```Java
log.debug(
    "Iniciando activación de préstamo. prestamoId={}",
    prestamoId
);
```

**Uso:** al comenzar operaciones complejas o relevantes cuyo procesamiento quieras seguir.

---

## Patrón B. Operación completada

**Nivel:** INFO

```PlainText
[Operación] completada correctamente. [identificadores]
```

Ejemplos:

```Java
log.info(
    "Cliente modificado correctamente. clienteId={}",
    clienteId
);

```

```Java
log.info(
    "Préstamo activado correctamente. prestamoId={}",
    prestamoId
);

```

**Uso:** cuando una operación relevante termina correctamente.

---

## Patrón C. Validación o comprobación

**Nivel:** DEBUG

```PlainText
Comprobando [condición]. [contexto]
```

Ejemplos:

```Java
log.debug(
    "Comprobando estado de préstamo. prestamoId={}",
    prestamoId
);
```

```Java
log.debug(
    "Comprobando existencia de cliente. clienteId={}",
    clienteId
);
```

**Uso:** comprobaciones relevantes que ayudan a seguir la ejecución.

---

## Patrón D. Operación rechazada

**Nivel:** WARN o DEBUG

```PlainText
[Operación] rechazada. [identificadores] motivo=[CODIGO]
```

Ejemplos:

```Java
log.warn(
    "Desactivación de cliente rechazada. clienteId={} motivo=PRESTAMOS_ACTIVOS",
    clienteId
);
```

```Java
log.warn(
    "Registro de pago rechazado. prestamoId={} motivo=IMPORTE_INVALIDO",
    prestamoId
);
```

**Uso:** cuando una regla de negocio impide realizar una operación.

---

## Patrón E. Error técnico

**Nivel:** ERROR

```PlainText
Error al [operación]. [identificadores] codigo=[CODIGO]
```

Ejemplo:

```Java
log.error(
    "Error al actualizar préstamo. prestamoId={} codigo=ERROR_PERSISTENCIA",
    prestamoId,
    ex
);
```

**Uso:** fallos técnicos que necesitan diagnóstico.

---

## Patrón F. Procesos automáticos

**Nivel:** INFO / ERROR

```PlainText
Proceso [nombre] iniciado. ejecucionId=[ID]
```

```PlainText
Proceso [nombre] finalizado. ejecucionId=[ID] resultado=[RESULTADO]
```

Ejemplos:

```Java
log.info(
    "Proceso de detección de impagos iniciado. ejecucionId={}",
    ejecucionId
);
```

```Java
log.info(
    "Proceso de detección de impagos finalizado. ejecucionId={} cuotasEvaluadas={} cuotasActualizadas={}",
    ejecucionId,
    cuotasEvaluadas,
    cuotasActualizadas
);
```

**Uso:** tareas programadas, procesos masivos e integraciones.

---

# 6\. Convención por módulos de LoanManager

Esta sería la distribución que utilizaría siguiendo tu arquitectura.

| Módulo | Clases principales | Logs recomendados |
| --- | --- | --- |
| Configuración | `FiltroCorrelacion` | DEBUG de peticiones HTTP |
| API | Controladores REST | DEBUG excepcionalmente |
| Aplicación | Casos de uso | DEBUG, INFO, WARN |
| Dominio | Entidades y reglas | Normalmente ninguno |
| Infraestructura | Adaptadores de persistencia | DEBUG y errores técnicos específicos |
| Préstamos | Casos de uso de préstamos | INFO, WARN |
| Cuotas | Casos de uso de cuotas | DEBUG, INFO |
| Pagos | `RegistrarPagoCasoUso` | INFO, WARN |
| Impagos | Procesos programados | INFO, WARN, ERROR |
| Seguridad | Autenticación y autorización | INFO, WARN |
| Auditoría | Registro de eventos | DEBUG, ERROR |
| Excepciones | `ManejadorGlobalExcepciones` | WARN, ERROR |

## 6.1. Clientes

Registraría:

- Creaciones.
- Modificaciones.
- Desactivaciones.
- Rechazos por duplicidad.
- Rechazos por préstamos activos.

No registraría cada consulta individual a clientes en INFO.

## 6.2. Préstamos

Registraría:

- Creación de solicitudes.
- Envío a aprobación.
- Aprobación o rechazo.
- Formalización.
- Activación.
- Cancelación.
- Transiciones inválidas.

Ejemplo:

```Java
log.info(
    "Estado de préstamo actualizado. prestamoId={} estadoAnterior={} estadoNuevo={}",
    prestamoId,
    estadoAnterior,
    estadoNuevo
);
```

## 6.3. Cuotas y amortización

Registraría:

- Inicio de cálculos complejos en DEBUG.
- Finalización de generación de planes en INFO.
- Inconsistencias de cálculo en ERROR cuando representen un fallo técnico.

Ejemplo:

```Java
log.info(
    "Plan de amortización generado. prestamoId={} numeroCuotas={}",
    prestamoId,
    numeroCuotas
);

```

No registraría cada cuota individual en INFO.

## 6.4. Pagos

Registraría:

- Pagos confirmados.
- Pagos rechazados.
- Conflictos de idempotencia.
- Conflictos de concurrencia.
- Reversiones.

Ejemplo:

```Java
log.info(
    "Pago registrado correctamente. pagoId={} prestamoId={}",
    pagoId,
    prestamoId
);
```

Para reintentos idempotentes:

```Java
log.debug(
    "Solicitud de pago repetida. prestamoId={} resultado=RESPUESTA_REUTILIZADA",
    prestamoId
);
```

Una petición repetida correctamente no debería considerarse automáticamente un error.

Esto es especialmente importante porque LoanManager contempla pagos transaccionales, parciales e idempotentes.

## 6.5. Impagos

Registraría:

- Inicio del proceso.
- Finalización del proceso.
- Número de cuotas evaluadas.
- Número de cuotas actualizadas.
- Fallos durante el procesamiento.

Evitaría generar un INFO por cada cuota vencida cuando se procesen grandes volúmenes.

## 6.6. Seguridad

Registraría:

- Autenticaciones correctas relevantes.
- Autenticaciones fallidas.
- Accesos denegados.
- Bloqueos de usuarios.
- Cambios de roles.

Ejemplo:

```Java
log.warn(
    "Acceso denegado. recurso={} motivo=PERMISOS_INSUFICIENTES",
    recurso
);
```

Nunca incluiría contraseñas, JWT ni credenciales en los mensajes.

---

# 7\. Política de excepciones y duplicidad

Establecería una regla adicional:

**Cada excepción debe registrarse una sola vez con el nivel adecuado.**

Por ejemplo, imagina que ocurre un error inesperado al guardar un cliente.

El flujo sería:

1. `AdaptadorRepositorioCliente` detecta el fallo y propaga la excepción.
2. `CrearClienteCasoUso` no necesita registrarla de nuevo si no aporta contexto adicional.
3. `ManejadorGlobalExcepciones` registra el ERROR con su stack trace.
4. La API devuelve HTTP 500 con el `correlationId`.

Ejemplo:

```Java
log.error(
    "Error inesperado al procesar petición. codigo=ERROR_INTERNO",
    ex
);
```

En cambio, para una excepción de negocio esperada, puedes registrar el rechazo en el caso de uso y evitar repetirlo en el manejador.

**El objetivo es evitar que un único problema genere tres o cuatro registros de ERROR.**

---

# 8\. Logs frente a auditoría

LoanManager tiene un requisito específico de auditoría para reconstruir operaciones sobre clientes, préstamos y pagos.

Por tanto, establecería esta separación:

| Logs técnicos | Auditoría funcional |
| --- | --- |
| Diagnostican la ejecución | Reconstruye operaciones |
| SLF4J \+ Logback | `EventoAuditoria` |
| Identifican errores | Identifica cambios y responsables |
| Retención operativa | Retención según política de auditoría |
| Pueden incluir stack traces | Conserva datos funcionales autorizados |

Por ejemplo, aprobar un préstamo puede generar:

**Log:**

```PlainText
Préstamo aprobado. prestamoId=123
```

**Auditoría:**

```Json
{
  "tipoEntidad": "PRESTAMO",
  "entidadId": "123",
  "tipoOperacion": "CAMBIO_ESTADO",
  "estadoAnterior": "PENDIENTE_APROBACION",
  "estadoNuevo": "APROBADO",
  "resultado": "CORRECTO"
}

```

El ejemplo es ilustrativo; en la implementación real `entidadId` utilizaría el UUID correspondiente.

La auditoría debe persistirse de forma consistente con la transacción de negocio. Los logs no ofrecen esa garantía por sí mismos.

Esta separación sigue los requisitos de Requisitos Auditoría.

---

# 9\. Reglas de seguridad y calidad de logs

Establecería las siguientes normas obligatorias.

### Información permitida

- UUID internos de clientes, préstamos y pagos.
- Estados de las operaciones.
- Códigos de error.
- Resultados técnicos.
- Tiempos de ejecución.
- Contadores de procesamiento.
- Identificadores de correlación.

### Información que debe evitarse

- Contraseñas y hashes.
- Tokens JWT.
- DNI/NIE completos.
- Correos y teléfonos personales.
- Cuerpos completos de peticiones.
- Datos bancarios sensibles innecesarios.
- Consultas SQL con parámetros confidenciales.

Estas restricciones son coherentes con Requisitos Seguridad.

Además:

1. Utilizar siempre placeholders `{}` de SLF4J.
2. No concatenar cadenas innecesariamente.
3. No registrar objetos completos mediante `toString()`.
4. Evitar logs dentro de bucles masivos.
5. No utilizar `System.out.println()` para logging.
6. No registrar errores que ya se han registrado en otra capa.
7. Limitar TRACE y DEBUG en producción.
8. Configurar rotación y retención de ficheros.
9. Evitar incluir datos proporcionados por usuarios sin sanitizarlos, para prevenir inyección de líneas en los logs.

---

# 10\. Configuración por entornos

Separaría los niveles según el entorno.

| Entorno | Nivel aplicación | Objetivo |
| --- | --- | --- |
| Local | DEBUG | Facilitar el desarrollo |
| Test | INFO | Verificar comportamiento sin exceso de ruido |
| Producción | INFO | Observabilidad operativa |
| Diagnóstico puntual | DEBUG / TRACE | Investigar problemas específicos |

En producción, los logs deberían enviarse preferentemente a la salida estándar del contenedor y recogerse mediante una plataforma centralizada.

Tu roadmap ya contempla evolucionar hacia Grafana, Loki y OpenTelemetry, por lo que esta convención puede servir como base para esa fase.

---

# 11\. Ejemplo completo de una operación

Imagina que un usuario registra un cliente correctamente.

### Petición HTTP

```HTTP
POST /api/v1/clientes
```

### Logs generados

```PlainText
DEBUG [correlationId=abc-123] FiltroCorrelacion - Petición HTTP iniciada. metodo=POST ruta=/api/v1/clientes
DEBUG [correlationId=abc-123] CrearClienteCasoUso - Iniciando creación de cliente
INFO  [correlationId=abc-123] CrearClienteCasoUso - Cliente creado correctamente. clienteId=456
DEBUG [correlationId=abc-123] FiltroCorrelacion - Petición HTTP finalizada. metodo=POST ruta=/api/v1/clientes status=201

```

La fecha y la clase se incorporarían mediante el patrón de Logback configurado.

Ahora imagina que el documento ya existe:

```PlainText
DEBUG [correlationId=def-456] CrearClienteCasoUso - Iniciando creación de cliente
WARN  [correlationId=def-456] CrearClienteCasoUso - Creación de cliente rechazada. motivo=DOCUMENTO_DUPLICADO
DEBUG [correlationId=def-456] FiltroCorrelacion - Petición HTTP finalizada. metodo=POST ruta=/api/v1/clientes status=409

```

`DEBUG [correlationId=def-456] FiltroCorrelacion - Petición HTTP finalizada. metodo=POST ruta=/api/v1/clientes status=409`

Así puedes seguir el procesamiento completo de cada petición.

---

# 12\. Convención oficial resumida

Esta sería la versión que incorporaría a la documentación técnica de LoanManager.

### CONV\-LOG\-01. Niveles

- TRACE: detalle interno excepcional.
- DEBUG: seguimiento de ejecución.
- INFO: acontecimientos relevantes.
- WARN: anomalías y rechazos relevantes.
- ERROR: fallos técnicos.

### CONV\-LOG\-02. Formato

```PlainText
[Descripción]. campo1=valor1 campo2=valor2
```

### CONV\-LOG\-03. Idioma

Todos los mensajes funcionales estarán escritos en español.

### CONV\-LOG\-04. Identificadores

Los identificadores utilizarán camelCase:

```PlainText
clienteId
prestamoId
cuotaId
pagoId
ejecucionId
```

### CONV\-LOG\-05. Correlación

Todos los logs asociados a peticiones HTTP incluirán automáticamente el `correlationId` mediante MDC.

Los procesos programados utilizarán un identificador propio de ejecución.

### CONV\-LOG\-06. Excepciones

Cada fallo se registrará una sola vez con el contexto y nivel adecuados.

### CONV\-LOG\-07. Seguridad

No se registrarán credenciales ni datos personales o financieros innecesarios.

### CONV\-LOG\-08. Auditoría

Los logs técnicos no sustituirán los eventos persistentes de auditoría.

### CONV\-LOG\-09. Transacciones

No se registrará una operación como definitivamente completada antes de confirmar su transacción.

### CONV\-LOG\-10. Consistencia

Todos los módulos utilizarán los mismos patrones de mensajes, nombres de campos y criterios de severidad.

---

## Mi recomendación final

Para LoanManager adoptaría **cinco patrones principales**:

| Acontecimiento | Nivel | Patrón |
| --- | --- | --- |
| Inicio | DEBUG | `Iniciando [operación]. [contexto]` |
| Comprobación | DEBUG | `Comprobando [condición]. [contexto]` |
| Éxito | INFO | `[Operación] completada correctamente. [identificadores]` |
| Rechazo | WARN | `[Operación] rechazada. motivo=[CODIGO]` |
| Error | ERROR | `Error al [operación]. codigo=[CODIGO]` |

Y añadiría un sexto patrón específico para procesos automáticos, con `ejecucionId` y contadores de resultado.

**La decisión más importante es mantener los mensajes sencillos y consistentes.** No necesitas registrar cada paso de LoanManager, sino aquellos acontecimientos que te permitan comprender qué ocurrió, localizar una operación y diagnosticar un problema.

Con esta convención tendrás una base de logging homogénea para el monolito modular actual y preparada para evolucionar hacia una aplicación Cloud\-Native con observabilidad centralizada.

