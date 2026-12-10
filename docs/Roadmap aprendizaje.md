Sí. Para que tu aplicación te sirva como **proyecto de portfolio Backend \+ Cloud \+ DevOps**, te recomiendo continuar con **LoanManager**, la aplicación de préstamos planteada en tu roadmap. La clave es comenzar con un monolito bien estructurado y añadir capacidades Cloud progresivamente, no intentar construir microservicios desde el primer día.

# 1\. Stack tecnológico recomendado

## Backend

| Área | Tecnología | Motivo |
| --- | --- | --- |
| Lenguaje | **Java 21 LTS** | Versión estable y apropiada para proyectos profesionales |
| Framework | **Spring Boot 3** | Muy utilizado en Backend empresarial |
| Construcción | **Maven** | Dependencias, compilación y tests |
| API | **Spring Web / REST** | Exposición de endpoints HTTP |
| Persistencia | **Spring Data JPA \+ Hibernate** | Acceso a base de datos |
| Migraciones | **Flyway** | Versionado del esquema SQL |
| Validación | **Jakarta Bean Validation** | Validar peticiones de entrada |
| Documentación | **OpenAPI \+ Swagger UI** | Documentar y probar la API |
| Mapeo | **MapStruct** | Separar entidades y DTO |
| Utilidades | **Lombok**, opcional | Reducir código repetitivo |

Para empezar, utilizaría una arquitectura por capas:

```PlainText
Controller
    ↓
Service
    ↓
Repository
    ↓
PostgreSQL
```

Cuando avance el proyecto, puedes reorganizarla siguiendo **arquitectura hexagonal**, pero no necesitas hacerlo en la primera versión.

## Datos e infraestructura

| Área | Tecnología |
| --- | --- |
| Base de datos | **PostgreSQL 16 o superior** |
| Caché | **Redis**, en una fase posterior |
| Contenedores | **Docker \+ Docker Compose** |
| Cloud | **Oracle Cloud Infrastructure (OCI)** |
| Infraestructura como código | **Terraform** |
| CI/CD | **GitHub Actions** |
| Registro de imágenes | **OCI Container Registry** |
| Orquestación | **Kubernetes local \+ OKE** |
| Packaging Kubernetes | **Helm**, posteriormente |
| Métricas | **Spring Boot Actuator \+ Micrometer \+ Prometheus** |
| Visualización | **Grafana** |
| Logs | **Loki**, opcional |
| Trazas | **OpenTelemetry**, en una etapa avanzada |
| Seguridad estática | **SonarQube o SonarCloud** |
| Dependencias | **Dependabot \+ OWASP Dependency\-Check** |
| Imágenes Docker | **Trivy** |

Estas tecnologías siguen las etapas de Docker, OCI, Terraform, CI/CD, Kubernetes, observabilidad y DevSecOps que aparecen en tu roadmap.

---

# 2\. Requisitos funcionales de LoanManager

No necesitas implementar todos de golpe. Los dividiría por versiones.

## Versión 1: núcleo Backend

### Usuarios y autenticación

- Registro e inicio de sesión.
- Autenticación mediante **JWT**.
- Roles:
    - `ADMIN`
    - `GESTOR`
    - `CONSULTA`
- Bloqueo de operaciones según el rol.
- Cambio de contraseña.
- Registro de fecha del último acceso.

### Clientes

- Crear, consultar, modificar y desactivar clientes.
- Buscar por identificador, nombre o documento.
- Diferenciar entre cliente activo e inactivo.
- Evitar documentos duplicados.
- No eliminar físicamente los clientes con préstamos.

Ejemplos:

```HTTP
POST   /api/v1/clientes
GET    /api/v1/clientes/{id}
GET    /api/v1/clientes?documento=12345678A
PUT    /api/v1/clientes/{id}
PATCH  /api/v1/clientes/{id}/estado
```

### Préstamos

Cada préstamo podría contener:

- identificador
- cliente
- capital inicial
- capital pendiente
- tipo de interés
- plazo en meses
- fecha de formalización
- fecha del primer vencimiento
- periodicidad
- sistema de amortización
- estado

Estados:

```PlainText
BORRADOR
APROBADO
ACTIVO
VENCIDO
CANCELADO
IMPAGADO
```

Operaciones:

- Simular un préstamo.
- Crear una solicitud.
- Aprobar o rechazar.
- Formalizar y activar.
- Consultar capital pendiente.
- Cancelar anticipadamente.

### Plan de amortización

Implementaría inicialmente el **sistema francés**, con cuotas constantes.

La aplicación debe calcular:

- número de cuota
- fecha de vencimiento
- cuota total
- principal amortizado
- interés
- capital pendiente
- estado de la cuota

Ejemplo de respuesta:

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

Para los cálculos monetarios utiliza `BigDecimal`, nunca `double` ni `float`. Define además una política explícita de redondeo, por ejemplo dos decimales con `RoundingMode.HALF_EVEN`.

### Pagos

- Registrar el pago de una cuota.
- Impedir duplicar el mismo pago.
- Permitir pagos parciales.
- Registrar pagos anticipados.
- Aplicar primero intereses y después principal.
- Actualizar el capital pendiente.
- Marcar la cuota como pagada cuando corresponda.

### Impagos

- Detectar cuotas vencidas y no pagadas.
- Calcular días de atraso.
- Cambiar el estado de la cuota.
- Consultar préstamos con impagos.
- Registrar regularizaciones.

---

# 3\. Modelo de datos inicial

Empezaría con estas tablas:

```PlainText
USERS
ROLES
USER_ROLES
CUSTOMERS
LOANS
AMORTIZATION_INSTALLMENTS
PAYMENTS
PAYMENT_ALLOCATIONS
AUDIT_EVENTS
OUTBOX_EVENTS

```

`AUDIT_EVENTSOUTBOX_EVENTS`

Relaciones principales:

```PlainText
CUSTOMER 1 ─── N LOAN
LOAN     1 ─── N AMORTIZATION_INSTALLMENT
LOAN     1 ─── N PAYMENT
PAYMENT  1 ─── N PAYMENT_ALLOCATION
```

En `PAYMENT_ALLOCATION` puedes guardar qué parte del pago se aplicó a:

- principal
- intereses
- comisión
- interés de demora

Eso es mejor que guardar únicamente el importe total del pago.

## Reglas técnicas de la base de datos

- Claves primarias UUID.
- Claves foráneas en todas las relaciones.
- Restricciones `NOT NULL`.
- Restricciones `UNIQUE` para documento de cliente e identificadores de operación.
- Índices sobre:
    - documento del cliente
    - estado del préstamo
    - fecha de vencimiento
    - cliente del préstamo
- Migraciones con **Flyway**.
- Campos de auditoría:
    - `created_at`
    - `created_by`
    - `updated_at`
    - `updated_by`
    - `version`

El campo `version` te permitirá implementar **bloqueo optimista** y evitar que dos peticiones modifiquen simultáneamente el mismo préstamo.

---

# 4\. Requisitos técnicos importantes

## API REST

La API debería:

- Usar prefijo `/api/v1`.
- Aceptar y devolver JSON.
- Separar DTO de entidades JPA.
- Aplicar paginación en los listados.
- Permitir filtros y ordenación.
- Devolver códigos HTTP coherentes.
- Utilizar un formato uniforme para errores.
- Documentarse con OpenAPI.

Ejemplo de error:

```Json
{
  "timestamp": "2026-11-26T17:30:00Z",
  "status": 404,
  "code": "LOAN_NOT_FOUND",
  "message": "No existe el préstamo solicitado",
  "path": "/api/v1/prestamos/123",
  "correlationId": "174dc72d-5158-4536-b958-9db8521c5816"
}
```

## Idempotencia

Las operaciones de pago tendrían que aceptar una clave como:

```HTTP
Idempotency-Key: 5bbb84bd-758e-4e50-a216-fdc52aa242af
```

Si el cliente repite la petición por un error de red, la aplicación no debe registrar dos pagos. Es un requisito muy interesante para demostrar criterio profesional.

## Transacciones

Operaciones como registrar un pago deberían ser transaccionales:

```PlainText
Registrar pago
    ↓
Distribuir el importe
    ↓
Actualizar cuota
    ↓
Actualizar capital pendiente
    ↓
Generar evento de auditoría
```

Si falla cualquiera de los pasos, se revierte toda la operación.

---

# 5\. Tests que debería incluir

No te limites a pruebas unitarias.

## Pirámide de pruebas

### Unitarias

Con **JUnit 5 \+ Mockito**:

- cálculo de cuotas
- redondeos
- aplicación de pagos
- cálculo de días vencidos
- transiciones de estado

### Integración

Con **Spring Boot Test \+ Testcontainers**:

- repositorios contra PostgreSQL real
- migraciones Flyway
- endpoints REST
- autenticación
- transacciones

### Contrato de API

- Validar el contrato OpenAPI.
- Comprobar que los cambios no rompen los consumidores.

### End\-to\-end

Un flujo mínimo:

```PlainText
Crear cliente
→ crear préstamo
→ aprobarlo
→ generar plan de amortización
→ registrar un pago
→ comprobar el capital pendiente
```

El pipeline debería exigir:

- todos los tests correctos
- cobertura mínima inicial del **70 %**
- ninguna vulnerabilidad crítica
- análisis de calidad aprobado

No conviertas el porcentaje de cobertura en el objetivo. Es preferible cubrir bien los cálculos y reglas de negocio más importantes.

---

# 6\. Contenedores

## Dockerfile

Utilizaría una construcción multi\-stage:

```PlainText
Fase 1: Maven compila y ejecuta tests
Fase 2: imagen Java ligera ejecuta el JAR
```

El contenedor debería:

- ejecutarse con un usuario no root
- no contener contraseñas
- exponer únicamente el puerto necesario
- incluir un `healthcheck`
- utilizar una imagen base pequeña y mantenida
- fijar versiones de las imágenes

## Docker Compose

En local levantarías:

```PlainText
loan-api
postgres
redis
prometheus
grafana
```

Al principio basta con:

```PlainText
loan-api + postgres
```

Redis y observabilidad se añadirían después.

---

# 7\. Requisitos de Cloud con OCI

Primero desplegaría una arquitectura sencilla:

```PlainText
Internet
   ↓
Load Balancer
   ↓
Compute Linux
   ↓
Docker: LoanManager
   ↓
PostgreSQL
```

Después evolucionaría hacia:

```PlainText
Internet
   ↓
OCI Load Balancer
   ↓
OKE / Kubernetes
   ↓
LoanManager Pods
   ↓
PostgreSQL gestionado
```

## Recursos que definiría con Terraform

- VCN
- subred pública para el balanceador
- subred privada para aplicación y datos
- Internet Gateway
- NAT Gateway
- tablas de rutas
- Network Security Groups
- Compute inicialmente
- OKE en la fase avanzada
- Container Registry
- Vault para secretos
- políticas IAM
- logging y monitorización

Reglas recomendadas:

- La base de datos no debe tener IP pública.
- El Backend no debe permitir SSH desde cualquier IP.
- Solo el balanceador debe exponer HTTP/HTTPS.
- Los secretos no deben estar en Git, Terraform ni imágenes Docker.
- Terraform debe usar un estado remoto y protegido.

---

# 8\. CI/CD

Con **GitHub Actions**, establecería este flujo:

## Pull request

```PlainText
Compilar
→ tests unitarios
→ tests de integración
→ análisis Sonar
→ análisis de dependencias
→ validar Dockerfile
→ terraform fmt/validate
```

## Rama principal

```PlainText
Todo lo anterior
→ construir imagen
→ escanear con Trivy
→ publicar en OCI Container Registry
→ desplegar en desarrollo
→ smoke test
```

## Despliegue a producción

Lo dejaría con aprobación manual:

```PlainText
Aprobación
→ despliegue
→ comprobación de salud
→ rollback si falla
```

Utiliza etiquetas inmutables como el SHA del commit:

```PlainText
loan-manager:a83f91c
```

Evita desplegar `latest`, porque dificulta saber qué versión está realmente ejecutándose.

---

# 9\. Kubernetes

Para demostrar conocimientos suficientes, tu aplicación debería tener:

- `Deployment`
- `Service`
- `Ingress`
- `ConfigMap`
- `Secret`
- readiness probe
- liveness probe
- startup probe
- requests y limits de CPU/memoria
- `HorizontalPodAutoscaler`
- política de actualización rolling
- `PodDisruptionBudget`

Por ejemplo:

- mínimo: 2 réplicas
- escalado entre 2 y 5
- CPU request: 250 millicores
- memoria request: 256 MiB
- CPU limit: 500 millicores
- memoria limit: 512 MiB

Estos valores son un punto de partida para un laboratorio. Después debes ajustarlos con métricas reales, no tratarlos como valores universales.

---

# 10\. Observabilidad

Tu aplicación debería publicar:

```PlainText
/actuator/health
/actuator/prometheus
```

Y registrar:

- número de peticiones
- latencia
- errores HTTP
- conexiones de base de datos
- uso de CPU y memoria
- pagos procesados
- pagos rechazados
- préstamos con cuotas vencidas

Configura alertas de laboratorio como:

- más del 5 % de errores HTTP durante 5 minutos
- latencia p95 superior a 1 segundo
- aplicación no disponible durante 1 minuto
- pool de conexiones por encima del 80 %

Incluye un `correlationId` en cada petición para poder seguir una operación a través de los logs.

---

# 11\. Seguridad y DevSecOps

Como mínimo:

- Spring Security.
- OAuth2/OIDC o JWT.
- Contraseñas con Argon2 o bcrypt.
- Autorización por roles.
- TLS/HTTPS.
- Validación de entradas.
- Consultas parametrizadas.
- CORS restrictivo.
- Rate limiting.
- Auditoría de operaciones sensibles.
- Secretos en OCI Vault o Kubernetes Secrets integrados con un gestor externo.
- Enmascaramiento de datos personales en logs.
- Renovación y revocación de tokens.

En la pipeline:

```PlainText
Semgrep o Sonar
→ OWASP Dependency-Check
→ detección de secretos con Gitleaks
→ Trivy para imágenes
→ escaneo de Terraform con Checkov
```

Política inicial:

- **Crítica:** bloquea el despliegue.
- **Alta:** bloquea salvo excepción documentada.
- **Media/baja:** genera aviso y tarea.

---

# 12\. Qué implementaría primero

Tu primera entrega no debería contener Kubernetes, Redis ni microservicios. Haría este MVP:

### MVP Backend

- Spring Boot.
- PostgreSQL.
- Clientes.
- Préstamos.
- Plan de amortización francés.
- Cuotas.
- Pagos.
- JWT y roles.
- Flyway.
- OpenAPI.
- JUnit y Testcontainers.
- Docker Compose.

### Segunda entrega

- Despliegue en una VM de OCI.
- Infraestructura con Terraform.
- Pipeline con GitHub Actions.
- Registro de imágenes.
- HTTPS y gestión de secretos.

### Tercera entrega

- Kubernetes/OKE.
- Helm.
- Prometheus y Grafana.
- Redis.
- seguridad automatizada.
- alertas y rollback.

## Estructura del repositorio

```PlainText
loan-manager/
├── src/
├── docker/
├── terraform/
│   ├── modules/
│   └── environments/
├── kubernetes/
│   ├── base/
│   └── overlays/
├── helm/
├── monitoring/
├── .github/workflows/
├── compose.yaml
├── Dockerfile
├── pom.xml
├── openapi.yaml
├── README.md
└── docs/
    ├── architecture.md
    ├── decisions/
    └── diagrams/
```

Mi recomendación más importante es esta: **construye primero un monolito modular desplegable y observable**. Separarlo prematuramente en microservicios multiplicaría la complejidad de redes, transacciones, seguridad y Kubernetes sin aportar suficiente valor al aprendizaje inicial.

Así, tu aplicación demostraría una historia profesional completa: **desarrollo Backend, reglas bancarias, testing, contenedores, infraestructura Cloud, automatización, observabilidad y seguridad**, que es exactamente la evolución planteada en [Qué Hace un Ingeniero DevSecOps.page](https://m365.cloud.microsoft/chat/pages/eyJ1IjoiaHR0cHM6Ly9zcG8tZ2xvYmFsLmtwbWcuY29tL2NvbnRlbnRzdG9yYWdlL3g4Rk5PLXh0c2t1Q1JYMl9mTVRITFFIb18wMlhoaXBBbldPUjR6OUJGdzA%5FbmF2PWN6MGxNa1pqYjI1MFpXNTBjM1J2Y21GblpTVXlSbmc0Ums1UEpUSkVlSFJ6YTNWRFVsZ3lKVFZHWmsxVVNFeFJTRzhsTlVZd01saG9hWEJCYmxkUFVqUjZPVUpHZHpBbVpEMWlKVEl4TjBVeGNXbFRiRTh6VldsRE1sUm5jRTU0T1RGdmJqTm9KVFZHVjJWQmNIQndRMjR4YlZJeE9YZENZMnN5TjNST1RWUTRUMnR1VVhGRk1VOUpUMnd3U0ZKTEptWTlNREUwVUZaWE0xaEZWRlZTVTBOWFEwTTBVbEpHTTFFM1EwRkJSazVWUzFKUFV5WmpQU1V5UmcifQ?auth=2&EntityRepresentationId=cfb55caa-baac-4ef1-9d04-5521feab1c2b).

