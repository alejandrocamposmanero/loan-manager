# Arquitectura inicial de LoanManager en español

## 1\. Objetivo de la primera versión

LoanManager permitirá progresivamente:

1. Crear un cliente.
2. Simular un préstamo.
3. Crear una solicitud de préstamo.
4. Aprobar o rechazarla.
5. Formalizar y activar el préstamo.
6. Generar el plan de amortización francés.
7. Consultar cuotas.
8. Registrar pagos.
9. Actualizar el capital pendiente.
10. Detectar cuotas vencidas.
11. Consultar préstamos con impagos.
12. Gestionar usuarios y roles.

El primer objetivo funcional será más reducido:

```PlainText
Crear cliente
      ↓
Simular préstamo
      ↓
Crear préstamo
      ↓
Generar plan de amortización
      ↓
Consultar cuotas
```

Cuando esto funcione tendrás:

```PlainText
Swagger / Postman
       ↓
    API REST
       ↓
  Spring Boot
       ↓
      JPA
       ↓
  PostgreSQL
```

Es el núcleo definido previamente antes de introducir frontend, Kubernetes, Cloud o microservicios.

---

# 2\. Arquitectura general

```PlainText
┌──────────────────────────────────────────────┐
│                  CLIENTES                    │
│                                              │
│ Swagger / Postman       React (posteriormente)│
└──────────────────────┬───────────────────────┘
                       │ HTTP + JSON
                       ▼
┌──────────────────────────────────────────────┐
│              BACKEND LOANMANAGER             │
│                                              │
│  ┌────────────────────────────────────────┐  │
│  │ API REST                               │  │
│  │ Controladores + DTO + Validaciones     │  │
│  └────────────────────┬───────────────────┘  │
│                       ▼                      │
│  ┌────────────────────────────────────────┐  │
│  │ Aplicación                             │  │
│  │ Casos de uso + Transacciones           │  │
│  └────────────────────┬───────────────────┘  │
│                       ▼                      │
│  ┌────────────────────────────────────────┐  │
│  │ Dominio                                │  │
│  │ Clientes, préstamos, cuotas, pagos     │  │
│  │ y reglas de negocio                    │  │
│  └────────────────────┬───────────────────┘  │
│                       ▼                      │
│  ┌────────────────────────────────────────┐  │
│  │ Infraestructura                        │  │
│  │ JPA + repositorios + seguridad         │  │
│  │ + auditoría + eventos                  │  │
│  └────────────────────┬───────────────────┘  │
└───────────────────────┼──────────────────────┘
                        │ JDBC
                        ▼
┌──────────────────────────────────────────────┐
│                  POSTGRESQL                  │
│                                              │
│ Clientes, préstamos, cuotas, pagos,         │
│ usuarios, auditoría y eventos               │
└──────────────────────────────────────────────┘
```

La aplicación seguirá siendo inicialmente un **monolito modular**. Separarla prematuramente en microservicios añadiría complejidad de redes, transacciones y despliegue sin aportar suficiente valor a esta primera etapa.

---

# 3\. Stack inicial

No cambia ninguna tecnología.

| Área | Tecnología |
| --- | --- |
| Lenguaje | Java 21 LTS |
| Framework | Spring Boot 3 |
| Construcción | Maven |
| API | Spring Web / REST |
| Persistencia | Spring Data JPA \+ Hibernate |
| Base de datos | PostgreSQL 16\+ |
| Migraciones | Flyway |
| Validación | Jakarta Bean Validation |
| Documentación | OpenAPI \+ Swagger UI |
| Mapeo | MapStruct |
| Seguridad | Spring Security |
| Tests | JUnit 5 \+ Mockito \+ Testcontainers |
| Contenedores | Docker \+ Docker Compose |

Es el stack establecido en los requisitos de LoanManager.

Inicialmente instalaría:

```PlainText
Spring Web
Spring Data JPA
PostgreSQL Driver
Jakarta Bean Validation
Flyway
Spring Boot Test
Testcontainers
springdoc-openapi
```

Y añadiría Spring Security y MapStruct cuando Clientes y Préstamos ya funcionen.

---

# 4\. Organización del código

Aquí sí cambiaríamos los nombres para utilizar español.

En vez de:

```PlainText
customer
loan
installment
payment
```

utilizaremos:

```PlainText
cliente
prestamo
cuota
pago
```

La estructura:

```PlainText
com.alejandro.gestorprestamos
│
├── cliente
│   ├── api
│   ├── aplicacion
│   ├── dominio
│   └── infraestructura
│
├── prestamo
│   ├── api
│   ├── aplicacion
│   ├── dominio
│   └── infraestructura
│
├── cuota
│   ├── api
│   ├── aplicacion
│   ├── dominio
│   └── infraestructura
│
├── pago
│   ├── api
│   ├── aplicacion
│   ├── dominio
│   └── infraestructura
│
├── impago
│   ├── aplicacion
│   ├── dominio
│   └── infraestructura
│
├── seguridad
├── auditoria
├── eventos
├── compartido
└── configuracion
```

La división sigue siendo por funcionalidad, con capas internas.

---

# 5\. Capa `api`

Contiene todo lo relacionado con HTTP.

Por ejemplo, para clientes:

```PlainText
cliente/
└── api/
    ├── ControladorCliente.java
    ├── PeticionCrearCliente.java
    ├── PeticionModificarCliente.java
    ├── RespuestaCliente.java
    ├── MapeadorClienteApi.java
    └── ManejadorExcepcionesCliente.java
```

El controlador tendrá responsabilidades muy concretas:

```PlainText
Petición HTTP
      ↓
ControladorCliente
      ↓
validación
      ↓
Caso de uso
      ↓
RespuestaCliente
      ↓
JSON
```

No debe contener reglas como:

```PlainText
calcular cuota
distribuir pago
calcular intereses
determinar impago
```

Esas pertenecen al dominio.

---

# 6\. Capa `aplicacion`

Aquí estarían los casos de uso.

```PlainText
CrearClienteCasoUso
ModificarClienteCasoUso
CrearPrestamoCasoUso
SimularPrestamoCasoUso
AprobarPrestamoCasoUso
ActivarPrestamoCasoUso
RegistrarPagoCasoUso
BuscarCuotasVencidasCasoUso
```

Por ejemplo:

```PlainText
RegistrarPagoCasoUso
        │
        ├── Validar Idempotency-Key
        │
        ├── Obtener préstamo
        │
        ├── Registrar pago
        │
        ├── Distribuir importe
        │
        ├── Actualizar cuotas
        │
        ├── Actualizar capital pendiente
        │
        ├── Registrar auditoría
        │
        └── Generar evento
```

Toda esa operación debe ejecutarse como una única transacción. Si falla uno de los pasos, se revierte todo. Es el comportamiento transaccional originalmente exigido para el procesamiento de pagos.

---

# 7\. Capa `dominio`

Aquí reside el negocio bancario.

Clases principales:

```PlainText
Cliente
Prestamo
Cuota
Pago
AsignacionPago
Dinero
TipoInteres
EstadoPrestamo
EstadoCuota
TipoPago
SistemaAmortizacion
```

Por ejemplo:

```Java
public enum EstadoPrestamo {
    BORRADOR,
    PENDIENTE_APROBACION,
    APROBADO,
    RECHAZADO,
    ACTIVO,
    VENCIDO,
    IMPAGADO,
    CANCELADO,
    AMORTIZADO
}

```

`    BORRADOR,    PENDIENTE_APROBACION,    APROBADO,    RECHAZADO,    ACTIVO,    VENCIDO,    IMPAGADO,    CANCELADO,    AMORTIZADO}`

El dominio controla preguntas como:

```PlainText
¿Se puede aprobar este préstamo?
¿Puede activarse?
¿Puede cancelarse?
¿Cuánto capital queda pendiente?
¿Cómo se distribuye un pago?
¿Está una cuota vencida?
¿Está el préstamo en situación de impago?

```

El dominio no debería necesitar saber qué es HTTP ni cómo se representa el préstamo en JSON.

---

# 8\. Clientes

## Entidad `Cliente`

```PlainText
Cliente
├── id: UUID
├── nombre
├── apellidos
├── tipoDocumento
├── numeroDocumento
├── email
├── telefono
├── estado
├── fechaCreacion
├── fechaActualizacion
└── version
```

Estados:

```Java
public enum EstadoCliente {
    ACTIVO,
    INACTIVO
}
```

Requisitos:

- Crear.
- Consultar.
- Modificar.
- Desactivar.
- Buscar por identificador.
- Buscar por nombre.
- Buscar por documento.
- Evitar documentos duplicados.
- No eliminar físicamente clientes que tengan préstamos.

Todos ellos forman parte del dominio ya definido para clientes.

## API

```HTTP
POST   /api/v1/clientes
GET    /api/v1/clientes
GET    /api/v1/clientes/{id}
PUT    /api/v1/clientes/{id}
PATCH  /api/v1/clientes/{id}/estado
```

Por ejemplo:

```Json
{
  "nombre": "Alejandro",
  "apellidos": "Campos",
  "tipoDocumento": "DNI",
  "numeroDocumento": "12345678A",
  "email": "alejandro@example.com",
  "telefono": "600000000"
}
```

Respuesta:

```Json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "nombre": "Alejandro",
  "apellidos": "Campos",
  "tipoDocumento": "DNI",
  "numeroDocumento": "12345678A",
  "estado": "ACTIVO"
}
```

---

# 9\. Préstamos

La entidad principal sería:

```PlainText
Prestamo
├── id: UUID
├── numeroPrestamo
├── clienteId
├── capitalInicial
├── capitalPendiente
├── tipoInteresAnual
├── plazoMeses
├── fechaFormalizacion
├── fechaPrimerVencimiento
├── periodicidad
├── sistemaAmortizacion
├── estado
├── fechaCreacion
├── fechaActualizacion
└── version
```

Estados:

```Java
public enum EstadoPrestamo {
    BORRADOR,
    PENDIENTE_APROBACION,
    APROBADO,
    RECHAZADO,
    ACTIVO,
    VENCIDO,
    IMPAGADO,
    CANCELADO,
    AMORTIZADO
}

```

`    BORRADOR,    PENDIENTE_APROBACION,    APROBADO,    RECHAZADO,    ACTIVO,    VENCIDO,    IMPAGADO,    CANCELADO,    AMORTIZADO}`

Relación:

```PlainText
Cliente
  │
  │ 1
  │
  │ N
  ↓
Prestamo
```

El dominio controlará las transiciones válidas.

Por ejemplo:

```PlainText
BORRADOR
    ↓
PENDIENTE_APROBACION
    ├────────→ RECHAZADO
    │
    └────────→ APROBADO
                   ↓
                 ACTIVO
                   │
          ┌────────┼───────────┐
          ↓        ↓           ↓
       VENCIDO  AMORTIZADO  CANCELADO
          ↓
       IMPAGADO
```

No se podrá convertir arbitrariamente:

```PlainText
BORRADOR → AMORTIZADO
```

El propio dominio lo impedirá.

---

# 10\. Simulación de préstamos

Antes de guardar un préstamo implementaría el simulador, tal y como establecimos en [Punto de partida app.page](https://m365.cloud.microsoft/chat/pages/eyJ1IjoiaHR0cHM6Ly9zcG8tZ2xvYmFsLmtwbWcuY29tL2NvbnRlbnRzdG9yYWdlL3g4Rk5PLXh0c2t1Q1JYMl9mTVRITFFIb18wMlhoaXBBbldPUjR6OUJGdzA%5FbmF2PWN6MGxNa1pqYjI1MFpXNTBjM1J2Y21GblpTVXlSbmc0Ums1UEpUSkVlSFJ6YTNWRFVsZ3lKVFZHWmsxVVNFeFJTRzhsTlVZd01saG9hWEJCYmxkUFVqUjZPVUpHZHpBbVpEMWlKVEl4TjBVeGNXbFRiRTh6VldsRE1sUm5jRTU0T1RGdmJqTm9KVFZHVjJWQmNIQndRMjR4YlZJeE9YZENZMnN5TjNST1RWUTRUMnR1VVhGRk1VOUpUMnd3U0ZKTEptWTlNREUwVUZaWE0xaEhXRTFPTkZkRlJUZFlOVnBHV2xOUFJFUTBSVmxDU0V4V1VTWmpQU1V5UmcifQ?auth=2&EntityRepresentationId=33cb19d8-47a9-477c-9755-851a460980cc).

Endpoint:

```HTTP
POST /api/v1/simulaciones-prestamo
```

Petición:

```Json
{
  "capital": 10000.00,
  "tipoInteresAnual": 4.00,
  "plazoMeses": 36,
  "fechaPrimerVencimiento": "2027-01-01",
  "sistemaAmortizacion": "FRANCES"
}
```

Dentro del dominio tendrías:

```PlainText
CalculadorAmortizacion
          ↑
          │
CalculadorAmortizacionFrancesa
```

Una posible interfaz:

```Java
public interface CalculadorAmortizacion {
    PlanAmortizacion calcular(
        BigDecimal capital,
        BigDecimal tipoInteresAnual,
        int plazoMeses
    );
}

```

`    PlanAmortizacion calcular(        BigDecimal capital,        BigDecimal tipoInteresAnual,        int plazoMeses    );}`

Implementación:

```Java
public class CalculadorAmortizacionFrancesa
        implements CalculadorAmortizacion {
    @Override
    public PlanAmortizacion calcular(
            BigDecimal capital,
            BigDecimal tipoInteresAnual,
            int plazoMeses) {
        // Cálculo del sistema francés
    }
}

```

`    }}`

Esto deja preparada la arquitectura para poder incorporar posteriormente:

```PlainText
CalculadorAmortizacionFrancesa
CalculadorAmortizacionAlemana
CalculadorAmortizacionAmericana
```

sin cambiar el resto de la aplicación.

---

# 11\. Reglas económicas

Los cálculos utilizarán:

```Java
BigDecimal
```

y no:

```Java
double
float
```

La política inicial será:

```Java
RoundingMode.HALF_EVEN

```

con importes monetarios a dos decimales.

Por ejemplo:

```Java
private static final int DECIMALES_MONETARIOS = 2;
private static final RoundingMode MODO_REDONDEO =
        RoundingMode.HALF_EVEN;

```

`private static final RoundingMode MODO_REDONDEO =        RoundingMode.HALF_EVEN;`

Además, la última cuota se ajustará si fuera necesario para conseguir:

```PlainText
capitalPendiente final = 0,00 €
```

El uso de `BigDecimal` y una política de redondeo explícita son requisitos ya establecidos para el cálculo financiero de LoanManager.

---

# 12\. Cuotas

Entidad:

```PlainText
Cuota
├── id
├── prestamoId
├── numeroCuota
├── fechaVencimiento
├── importePrincipal
├── importeIntereses
├── importeComisiones
├── importeTotal
├── principalPagado
├── interesesPagados
├── importePendiente
├── estado
├── fechaPago
└── version
```

Estado:

```Java
public enum EstadoCuota {
    PENDIENTE,
    PARCIALMENTE_PAGADA,
    PAGADA,
    VENCIDA,
    CANCELADA
}

```

Relación:

```PlainText
Prestamo 1 ───── N Cuota
```

Una respuesta API podría ser:

```Json
{
  "numeroCuota": 1,
  "fechaVencimiento": "2027-01-01",
  "principal": 312.45,
  "intereses": 65.83,
  "importeTotal": 378.28,
  "capitalPendiente": 9687.55,
  "estado": "PENDIENTE"
}
```

Esto conserva el contenido funcional del plan de amortización definido originalmente.

---

# 13\. Pagos

Tendremos dos conceptos diferentes.

## `Pago`

Representa el dinero recibido:

```PlainText
Pago
├── id
├── prestamoId
├── importe
├── fechaPago
├── concepto
├── claveIdempotencia
├── estado
├── fechaCreacion
└── version
```

## `AsignacionPago`

Indica a qué se ha dedicado ese dinero:

```PlainText
AsignacionPago
├── id
├── pagoId
├── cuotaId
├── tipoAsignacion
└── importe
```

Por ejemplo:

```PlainText
Pago recibido: 500 €
        ↓
Asignaciones:
Intereses             40 €
Principal            430 €
Comisión              10 €
Interés de demora     20 €
                     ─────
Total                500 €

```

`Intereses             40 €Principal            430 €Comisión              10 €Interés de demora     20 €                     ─────Total                500 €`

La separación entre pago y asignación permite conservar cuánto se aplicó a principal, intereses, comisión e interés de demora, tal como establecen los requisitos.

La API:

```HTTP
POST /api/v1/prestamos/{id}/pagos
```

mantendrá:

```HTTP
Idempotency-Key: 5bbb84bd-758e-4e50-a216-fdc52aa242af
```

Por tanto, si una petición se repite por un problema de red:

```PlainText
PETICIÓN 1
   ↓
Pago registrado
PETICIÓN 2
misma Idempotency-Key
   ↓
NO registrar otro pago

```

`PETICIÓN 2misma Idempotency-Key   ↓NO registrar otro pago`

La operación de pago será transaccional e idempotente.

---

# 14\. Impagos

El módulo:

```PlainText
impago/
├── aplicacion/
├── dominio/
└── infraestructura/
```

gestionará:

- cuotas vencidas;
- días de atraso;
- préstamos vencidos;
- préstamos impagados;
- regularizaciones.

Podrás tener un proceso programado:

```PlainText
Buscar cuotas
fechaVencimiento < hoy
       Y
importePendiente > 0
       Y
estado != PAGADA
        ↓
Marcar cuota VENCIDA
        ↓
Calcular días de atraso
        ↓
Actualizar préstamo
        ↓
Registrar auditoría

```

`Registrar auditoría`

Inicialmente puede utilizarse `@Scheduled`.

No necesitamos Kafka, Pub/Sub ni Kubernetes para solucionar esto en la primera versión.

---

# 15\. Modelo de base de datos

También traduciría las tablas.

En lugar de:

```PlainText
CUSTOMERS
LOANS
AMORTIZATION_INSTALLMENTS
PAYMENTS
```

usaría:

```PlainText
USUARIOS
ROLES
USUARIOS_ROLES
CLIENTES
PRESTAMOS
CUOTAS_AMORTIZACION
PAGOS
ASIGNACIONES_PAGO
EVENTOS_AUDITORIA
EVENTOS_SALIDA
REGISTROS_IDEMPOTENCIA
```

Relaciones:

```PlainText
CLIENTE
   │
   │ 1
   │
   │ N
   ▼
PRESTAMO
   │
   ├──────── 1:N ──────► CUOTA_AMORTIZACION
   │
   └──────── 1:N ──────► PAGO
                            │
                            │ 1:N
                            ▼
                    ASIGNACION_PAGO
```

Se mantienen exactamente los requisitos técnicos:

- PK mediante UUID.
- FK explícitas.
- `NOT NULL`.
- `UNIQUE`.
- índices.
- Flyway.
- bloqueo optimista.
- auditoría.
- restricciones en base de datos.

---

# 16\. Campos de base de datos en español

Por ejemplo:

```Sql
CREATE TABLE clientes (
    id UUID PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    apellidos VARCHAR(150) NOT NULL,
    tipo_documento VARCHAR(20) NOT NULL,
    numero_documento VARCHAR(20) NOT NULL UNIQUE,
    email VARCHAR(255),
    telefono VARCHAR(30),
    estado VARCHAR(20) NOT NULL,
    fecha_creacion TIMESTAMP WITH TIME ZONE NOT NULL,
    fecha_actualizacion TIMESTAMP WITH TIME ZONE NOT NULL,
    version BIGINT NOT NULL
);
```

Préstamos:

```Sql
CREATE TABLE prestamos (
    id UUID PRIMARY KEY,
    numero_prestamo VARCHAR(50) NOT NULL UNIQUE,
    cliente_id UUID NOT NULL,
    capital_inicial NUMERIC(19,2) NOT NULL,
    capital_pendiente NUMERIC(19,2) NOT NULL,
    tipo_interes_anual NUMERIC(9,6) NOT NULL,
    plazo_meses INTEGER NOT NULL,
    fecha_formalizacion DATE,
    fecha_primer_vencimiento DATE NOT NULL,
    sistema_amortizacion VARCHAR(30) NOT NULL,
    estado VARCHAR(30) NOT NULL,
    fecha_creacion TIMESTAMP WITH TIME ZONE NOT NULL,
    fecha_actualizacion TIMESTAMP WITH TIME ZONE NOT NULL,
    version BIGINT NOT NULL,
    CONSTRAINT fk_prestamo_cliente
        FOREIGN KEY (cliente_id)
        REFERENCES clientes(id)
);

```

`    CONSTRAINT fk_prestamo_cliente        FOREIGN KEY (cliente_id)        REFERENCES clientes(id));`

Índices:

```Sql
CREATE INDEX idx_prestamos_cliente
    ON prestamos(cliente_id);
CREATE INDEX idx_prestamos_estado
    ON prestamos(estado);
CREATE INDEX idx_cuotas_fecha_vencimiento
    ON cuotas_amortizacion(fecha_vencimiento);
CREATE INDEX idx_cuotas_estado_vencimiento
    ON cuotas_amortizacion(estado, fecha_vencimiento);

```

`CREATE INDEX idx_cuotas_estado_vencimiento    ON cuotas_amortizacion(estado, fecha_vencimiento);`

---

# 17\. Flyway también en español

Las migraciones podrían quedar:

```PlainText
src/main/resources/db/migration/
V1__crear_tabla_clientes.sql
V2__crear_tabla_prestamos.sql
V3__crear_tabla_cuotas_amortizacion.sql
V4__crear_tabla_pagos.sql
V5__crear_tabla_asignaciones_pago.sql
V6__crear_tablas_seguridad.sql
V7__crear_tabla_eventos_auditoria.sql
V8__crear_tabla_eventos_salida.sql
V9__crear_tabla_registros_idempotencia.sql

```

`V1__crear_tabla_clientes.sqlV2__crear_tabla_prestamos.sqlV3__crear_tabla_cuotas_amortizacion.sqlV4__crear_tabla_pagos.sqlV5__crear_tabla_asignaciones_pago.sqlV6__crear_tablas_seguridad.sqlV7__crear_tabla_eventos_auditoria.sqlV8__crear_tabla_eventos_salida.sqlV9__crear_tabla_registros_idempotencia.sql`

El requisito de utilizar Flyway para versionar el esquema no cambia.

---

# 18\. API completamente en español

## Clientes

```HTTP
POST   /api/v1/clientes
GET    /api/v1/clientes
GET    /api/v1/clientes/{id}
PUT    /api/v1/clientes/{id}
PATCH  /api/v1/clientes/{id}/estado
```

## Simulaciones

```HTTP
POST /api/v1/simulaciones-prestamo
```

## Préstamos

```HTTP
POST /api/v1/prestamos
GET  /api/v1/prestamos
GET  /api/v1/prestamos/{id}
POST /api/v1/prestamos/{id}/aprobacion
POST /api/v1/prestamos/{id}/activacion
GET  /api/v1/prestamos/{id}/cuotas

```

`GET  /api/v1/prestamos/{id}/cuotas`

## Pagos

```HTTP
POST /api/v1/prestamos/{id}/pagos
GET /api/v1/prestamos/{id}/pagos

```

`GET /api/v1/prestamos/{id}/pagos`

## Impagos

Posteriormente:

```HTTP
GET /api/v1/prestamos?estado=IMPAGADO
GET /api/v1/cuotas?estado=VENCIDA
GET /api/v1/prestamos/{id}/impagos

```

La API conserva `/api/v1`, JSON, paginación, filtros, ordenación, DTO separados de JPA y documentación OpenAPI.

---

# 19\. DTO en español

Por ejemplo:

```Java
public record PeticionCrearCliente(
        String nombre,
        String apellidos,
        String tipoDocumento,
        String numeroDocumento,
        String email,
        String telefono
) {}

```

`) {}`

Respuesta:

```Java
public record RespuestaCliente(
        UUID id,
        String nombre,
        String apellidos,
        String tipoDocumento,
        String numeroDocumento,
        EstadoCliente estado
) {}

```

`) {}`

Y para crear un préstamo:

```Java
public record PeticionCrearPrestamo(
        UUID clienteId,
        BigDecimal capitalInicial,
        BigDecimal tipoInteresAnual,
        int plazoMeses,
        LocalDate fechaPrimerVencimiento,
        SistemaAmortizacion sistemaAmortizacion
) {}

```

`) {}`

---

# 20\. Errores

También traduciría los códigos.

En lugar de:

```PlainText
LOAN_NOT_FOUND
CUSTOMER_NOT_FOUND
PAYMENT_ALREADY_PROCESSED
```

utilizaría:

```PlainText
CLIENTE_NO_ENCONTRADO
DOCUMENTO_CLIENTE_YA_EXISTE
PRESTAMO_NO_ENCONTRADO
TRANSICION_ESTADO_PRESTAMO_INVALIDA
CUOTA_NO_ENCONTRADA
IMPORTE_PAGO_INVALIDO
PAGO_YA_PROCESADO
ERROR_VALIDACION
ERROR_INTERNO

```

`ERROR_VALIDACIONERROR_INTERNO`

Ejemplo:

```Json
{
  "timestamp": "2026-11-30T10:30:00Z",
  "status": 404,
  "codigo": "PRESTAMO_NO_ENCONTRADO",
  "mensaje": "No existe el préstamo solicitado",
  "ruta": "/api/v1/prestamos/8bd1ed8e",
  "correlationId": "174dc72d-5158-4536-b958-9db8521c5816",
  "erroresCampos": []
}
```

El formato homogéneo, junto con `correlationId`, sigue respondiendo al diseño original de errores.

---

# 21\. Seguridad

Clases:

```PlainText
Usuario
Rol
UsuarioRol
```

Roles:

```Java
public enum Rol {
    ADMIN,
    GESTOR,
    CONSULTA
}

```

`    ADMIN,    GESTOR,    CONSULTA}`

Mantendría los roles **exactamente así**, porque ya están expresados en español salvo `ADMIN` y forman parte del contrato de autorización.

Continuamos teniendo:

| Acción | CONSULTA | GESTOR | ADMIN |
| --- | --- | --- | --- |
| Consultar clientes | ✅ | ✅ | ✅ |
| Consultar préstamos | ✅ | ✅ | ✅ |
| Crear clientes | ❌ | ✅ | ✅ |
| Crear préstamos | ❌ | ✅ | ✅ |
| Aprobar préstamos | ❌ | ✅ | ✅ |
| Registrar pagos | ❌ | ✅ | ✅ |
| Administrar usuarios | ❌ | ❌ | ✅ |

Aquí añadiremos posteriormente Spring Security y JWT, respetando los requisitos originales.

---

# 22\. Tests en español

En vez de:

```PlainText
FrenchAmortizationCalculatorTest
PaymentAllocationServiceTest
LoanStatusTransitionTest
```

podemos tener:

```PlainText
CalculadorAmortizacionFrancesaTest
ServicioAsignacionPagoTest
TransicionEstadoPrestamoTest
CalculadorCuotaVencidaTest
DineroTest

```

Ejemplos:

```Java
@Test
void debeGenerarExactamenteTreintaYSeisCuotas() {
    // ...
}
@Test
void capitalPendienteDebeTerminarEnCero() {
    // ...
}
@Test
void debeRechazarCapitalNegativo() {
    // ...
}
@Test
void debePermitirPagoParcial() {
    // ...
}
@Test
void noDebeRegistrarDosVecesElMismoPago() {
    // ...
}

```

`@Testvoid noDebeRegistrarDosVecesElMismoPago() {    // ...}`

Seguiremos utilizando **JUnit 5 \+ Mockito** para unitarias y **Spring Boot Test \+ Testcontainers** para integración contra PostgreSQL real.

---

# 23\. Flujo E2E

Nuestro flujo de pruebas queda:

```PlainText
Crear cliente
      ↓
Simular préstamo
      ↓
Crear préstamo
      ↓
Solicitar aprobación
      ↓
Aprobar préstamo
      ↓
Activar préstamo
      ↓
Consultar plan de amortización
      ↓
Registrar pago
      ↓
Comprobar estado de cuota
      ↓
Comprobar capital pendiente
```

El pipeline mantendrá la cobertura mínima inicial del **70 %**, pero priorizando las reglas financieras y de negocio frente a perseguir el porcentaje por sí mismo.

---

# 24\. Estructura definitiva del backend

Así lo dejaría:

```PlainText
backend/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/alejandro/gestorprestamos/
│   │   │
│   │   │       ├── cliente/
│   │   │       │   ├── api/
│   │   │       │   ├── aplicacion/
│   │   │       │   ├── dominio/
│   │   │       │   └── infraestructura/
│   │   │       │
│   │   │       ├── prestamo/
│   │   │       │   ├── api/
│   │   │       │   ├── aplicacion/
│   │   │       │   ├── dominio/
│   │   │       │   └── infraestructura/
│   │   │       │
│   │   │       ├── cuota/
│   │   │       ├── pago/
│   │   │       ├── impago/
│   │   │       ├── usuario/
│   │   │       ├── seguridad/
│   │   │       ├── auditoria/
│   │   │       ├── eventos/
│   │   │       ├── compartido/
│   │   │       └── configuracion/
│   │   │
│   │   └── resources/
│   │       ├── db/
│   │       │   └── migration/
│   │       ├── application.yml
│   │       ├── application-local.yml
│   │       └── application-test.yml
│   │
│   └── test/
│       └── java/
│           └── com/alejandro/gestorprestamos/
│
└── pom.xml
```

---

# 25\. Repositorio completo

Mantendría **LoanManager** como nombre del proyecto aunque el código interno esté en español:

```PlainText
loan-manager/
│
├── backend/
│
├── frontend/
│
├── infraestructura/
│   ├── docker/
│   ├── terraform/
│   ├── kubernetes/
│   └── helm/
│
├── monitorizacion/
│   ├── prometheus/
│   └── grafana/
│
├── docs/
│   ├── arquitectura.md
│   ├── modelo-dominio.md
│   ├── api.md
│   │
│   └── decisiones/
│       ├── ADR-001-monolito-modular.md
│       ├── ADR-002-postgresql.md
│       └── ADR-003-bigdecimal.md
│
├── .github/
│   └── workflows/
│
├── compose.yaml
├── README.md
└── .gitignore
```

Aunque las carpetas de Terraform, Kubernetes, Helm y monitorización existan conceptualmente, **no trabajaría en ellas al principio**. La progresión sigue siendo construir la aplicación primero y añadir Docker, Cloud, Terraform, CI/CD, Kubernetes, observabilidad y DevSecOps posteriormente.

---

# 26\. Frontend

Cuando lleguemos a él, usaríamos igualmente nombres en español.

Por ejemplo:

```PlainText
src/
├── componentes/
│
├── paginas/
│   ├── clientes/
│   │   ├── ListaClientes.tsx
│   │   ├── FormularioCliente.tsx
│   │   └── DetalleCliente.tsx
│   │
│   ├── prestamos/
│   │   ├── ListaPrestamos.tsx
│   │   ├── FormularioPrestamo.tsx
│   │   ├── DetallePrestamo.tsx
│   │   └── SimuladorPrestamo.tsx
│   │
│   ├── pagos/
│   ├── impagos/
│   └── inicio/
│
├── servicios/
├── modelos/
├── hooks/
└── App.tsx
```

El stack seguirá siendo **TypeScript \+ React \+ Vite \+ React Router \+ TanStack Query \+ React Hook Form \+ Zod \+ Material UI**, dejando el frontend como complemento de tu orientación principal Backend \+ Cloud.

---

# 27\. Preparación para Risk Exposure Hub

Esta parte tampoco la cambiaría.

Cuando LoanManager esté suficientemente maduro, añadiremos un contrato para que otra aplicación pueda consumir su información.

Por ejemplo:

```HTTP
GET /api/v1/clientes/{id}/exposiciones
```

Respuesta:

```Json
{
  "sistemaOrigen": "LOAN_MANAGER",
  "documentoCliente": "12345678A",
  "fechaCalculo": "2026-11-30",
  "operaciones": [
    {
      "identificadorOperacion": "PRESTAMO-000123",
      "tipoProducto": "PRESTAMO_PERSONAL",
      "moneda": "EUR",
      "capitalPendiente": 82450.00,
      "importeVencido": 430.00
    }
  ]
}
```

Y entonces:

```PlainText
LoanManager
    │
    │ API REST
    ▼
Risk Exposure Hub
    │
    ▼
Normalización
    │
    ▼
Modelo común de exposición
```

De esta manera LoanManager sigue siendo **un sistema independiente que sabe gestionar préstamos**, mientras que Risk Exposure Hub se convierte posteriormente en la aplicación responsable de integrar distintas fuentes y calcular la exposición agregada.

---

# 28\. El orden de implementación tampoco cambia

### Fase A: infraestructura mínima

```PlainText
Repositorio Git
→ Spring Boot
→ Maven
→ PostgreSQL con Docker
→ JPA
→ Flyway
→ /health
```

### Fase B: clientes

```PlainText
Cliente
→ RepositorioCliente
→ ServicioCliente / casos de uso
→ ControladorCliente
→ DTO
→ validaciones
→ excepciones
→ tests
```

### Fase C: préstamos

```PlainText
Prestamo
→ EstadoPrestamo
→ SimuladorPrestamo
→ CalculadorAmortizacionFrancesa
→ BigDecimal
→ Cuota
→ persistencia
→ tests
```

### Fase D: seguridad

```PlainText
Usuario
→ Rol
→ Spring Security
→ JWT
→ autenticación
→ autorización
```

### Fase E: pagos

```PlainText
Pago
→ AsignacionPago
→ pagos completos
→ pagos parciales
→ pagos anticipados
→ idempotencia
→ auditoría
→ impagos
```

### Fase F: frontend

```PlainText
TypeScript
→ React + Vite
→ Material UI
→ clientes
→ préstamos
→ simulación
→ cuotas
→ pagos
→ login
```

### Fase G: DevOps / Cloud

```PlainText
Docker
→ CI/CD
→ Cloud
→ Terraform
→ Kubernetes
→ observabilidad
→ DevSecOps
```

Esta progresión mantiene intacto el planteamiento anterior, incluido el desarrollo local y gradual antes de introducir toda la infraestructura.

## Un matiz que sí te recomiendo

Aunque hagamos **el código de dominio en español**, no traduciría los nombres propios de tecnologías ni determinadas convenciones externas.

Por ejemplo:

**Sí traduciría:**

```Java
Cliente
Prestamo
Cuota
Pago
EstadoPrestamo
CalculadorAmortizacionFrancesa
RepositorioPrestamo
CrearPrestamoCasoUso
PeticionCrearPrestamo
RespuestaPrestamo
```

**No traduciría:**

```PlainText
BigDecimal
UUID
LocalDate
Spring Boot
Spring Security
PostgreSQL
Flyway
OpenAPI
Docker
Dockerfile
Kubernetes
Terraform
HTTP
JSON
JWT
Idempotency-Key
Content-Type
```

Así tienes una división muy natural: **todo tu dominio bancario está expresado en español**, mientras que los conceptos propios de Java, Spring, HTTP y la infraestructura conservan su terminología estándar.

Y para tu aprendizaje puede resultarte incluso más sencillo. Cuando veas:

```PlainText
ControladorPrestamo
      ↓
CrearPrestamoCasoUso
      ↓
Prestamo
      ↓
RepositorioPrestamo
      ↓
PostgreSQL
```

vas a poder identificar muy claramente **qué función cumple cada pieza**, que me parece más importante en esta primera fase que seguir una convención anglosajona exclusivamente por costumbre.

