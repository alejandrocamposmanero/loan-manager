Sí. **Prácticamente todo el stack que te propuse para LoanManager puede montarse gratis**, especialmente para aprender y desarrollar localmente. En [Requisitos Aplicación.page](https://m365.cloud.microsoft/chat/pages/eyJ1IjoiaHR0cHM6Ly9zcG8tZ2xvYmFsLmtwbWcuY29tL2NvbnRlbnRzdG9yYWdlL3g4Rk5PLXh0c2t1Q1JYMl9mTVRITFFIb18wMlhoaXBBbldPUjR6OUJGdzA%5FbmF2PWN6MGxNa1pqYjI1MFpXNTBjM1J2Y21GblpTVXlSbmc0Ums1UEpUSkVlSFJ6YTNWRFVsZ3lKVFZHWmsxVVNFeFJTRzhsTlVZd01saG9hWEJCYmxkUFVqUjZPVUpHZHpBbVpEMWlKVEl4TjBVeGNXbFRiRTh6VldsRE1sUm5jRTU0T1RGdmJqTm9KVFZHVjJWQmNIQndRMjR4YlZJeE9YZENZMnN5TjNST1RWUTRUMnR1VVhGRk1VOUpUMnd3U0ZKTEptWTlNREUwVUZaWE0xaEZTalpWUXpOWVdGcFNXazVDTWxOT1ZraFBTRTVGV2xnMFZpWmpQU1V5UmcifQ?auth=2&EntityRepresentationId=3325553c-311e-49b5-ab40-8a60acba7f1b) habíamos planteado Java/Spring Boot, PostgreSQL, Docker, OCI, Terraform, GitHub Actions, Kubernetes, Prometheus/Grafana y herramientas DevSecOps.

La distinción importante es:

- 🟢 **Gratis/open source**: puedes usarlo sin pagar licencias.
- 🟡 **Gratis con límites**: hay free tier, especialmente en SaaS/Cloud.
- 🔴 **Infraestructura Cloud**: aunque el software sea gratuito, ejecutar máquinas, clusters, almacenamiento, tráfico, etc., puede generar coste.

## Tu stack y alternativas gratuitas

| Necesidad | Propuesta | ¿Gratis? | Alternativa gratuita |
| --- | --- | --- | --- |
| Lenguaje | Java 21 | 🟢 | OpenJDK / Eclipse Temurin |
| Backend | Spring Boot | 🟢 | Quarkus, Micronaut |
| Build | Maven | 🟢 | Gradle |
| ORM | Hibernate/JPA | 🟢 | MyBatis |
| Migraciones | Flyway | 🟢\* | Liquibase |
| API docs | OpenAPI/Swagger | 🟢 | springdoc\-openapi |
| Base de datos | PostgreSQL | 🟢 | MariaDB |
| Caché | Redis | 🟢\* | Valkey |
| Contenedores | Docker | 🟢\* | **Podman** |
| IaC | Terraform | 🟢\* | **OpenTofu** |
| CI/CD | GitHub Actions | 🟡 | Jenkins |
| Kubernetes | Kubernetes | 🟢 | k3s, minikube, kind |
| Helm | Helm | 🟢 | Kustomize |
| Métricas | Prometheus | 🟢 | VictoriaMetrics |
| Dashboards | Grafana | 🟢 | Grafana OSS |
| Logs | Loki | 🟢 | OpenSearch |
| Trazas | OpenTelemetry | 🟢 | Jaeger |
| Calidad | SonarQube | 🟢\* | Semgrep Community |
| Vulnerabilidades | Trivy | 🟢 | Grype |
| Dependencias | OWASP Dependency\-Check | 🟢 | Dependabot para repos compatibles |
| Secret scanning | Gitleaks | 🟢 | TruffleHog |
| IaC scanning | Checkov | 🟢 | Trivy |
| Testing | JUnit \+ Mockito | 🟢 | \- |
| Integración | Testcontainers | 🟢\* | Docker/Podman manual |

\* Algunas de estas tecnologías tienen diferentes productos, ediciones o condiciones de licencia. La versión que necesitas para un proyecto personal normalmente puede utilizarse sin coste.

---

# De hecho, podríamos hacer tu proyecto casi 100 % open source

Esto me parece una idea incluso mejor para tu aprendizaje.

Partiendo del stack que definimos en [Requisitos Aplicación.page](https://m365.cloud.microsoft/chat/pages/eyJ1IjoiaHR0cHM6Ly9zcG8tZ2xvYmFsLmtwbWcuY29tL2NvbnRlbnRzdG9yYWdlL3g4Rk5PLXh0c2t1Q1JYMl9mTVRITFFIb18wMlhoaXBBbldPUjR6OUJGdzA%5FbmF2PWN6MGxNa1pqYjI1MFpXNTBjM1J2Y21GblpTVXlSbmc0Ums1UEpUSkVlSFJ6YTNWRFVsZ3lKVFZHWmsxVVNFeFJTRzhsTlVZd01saG9hWEJCYmxkUFVqUjZPVUpHZHpBbVpEMWlKVEl4TjBVeGNXbFRiRTh6VldsRE1sUm5jRTU0T1RGdmJqTm9KVFZHVjJWQmNIQndRMjR4YlZJeE9YZENZMnN5TjNST1RWUTRUMnR1VVhGRk1VOUpUMnd3U0ZKTEptWTlNREUwVUZaWE0xaEZTalpWUXpOWVdGcFNXazVDTWxOT1ZraFBTRTVGV2xnMFZpWmpQU1V5UmcifQ?auth=2&EntityRepresentationId=3325553c-311e-49b5-ab40-8a60acba7f1b):

```PlainText
Java / OpenJDK
       ↓
Spring Boot
       ↓
PostgreSQL
       ↓
Maven
       ↓
JUnit + Mockito + Testcontainers
       ↓
Podman
       ↓
OpenTofu
       ↓
Kubernetes
       ↓
Helm
       ↓
Prometheus
       ↓
Grafana
       ↓
OpenTelemetry
```

Todo esto se puede aprender sin necesidad de comprar licencias.

---

# 🐳 ¿Y Docker?

Aquí haría una distinción.

Para tu aprendizaje **sí aprendería Docker**, porque profesionalmente te interesa conocerlo y en nuestro roadmap precisamente planteamos Docker antes que Kubernetes.

Pero también aprendería que existe:

**Podman**

Conceptualmente ambos te permiten trabajar con contenedores.

Muchos conocimientos son transferibles:

```Shell
docker build ...
docker run ...
docker ps
```

frente a:

```Shell
podman build ...
podman run ...
podman ps

```

Por tanto, yo **no sustituiría Docker en el roadmap**, porque quiero que puedas decir profesionalmente que sabes Docker.

---

# 🏗️ ¿Y Terraform?

Aquí tenemos otro caso interesante.

Puedes aprender **Terraform**, que es precisamente lo que hemos incluido en tu roadmap.

Pero una alternativa open source muy relevante es:

### OpenTofu

OpenTofu nació como alternativa compatible con Terraform.

Por eso conceptualmente aprenderías lo mismo:

```Terraform
resource "..." "..." {
}

```

`}`

y trabajarías con conceptos como:

```PlainText
providers
resources
variables
outputs
modules
state
plan
apply
```

### Para ti elegiría Terraform

De nuevo, porque tu objetivo también es mejorar profesionalmente.

Primero:

**Terraform**

y después puedes dedicar un rato a:

**OpenTofu**

No necesitas estudiar ambos desde cero.

---

# ⚙️ ¿Y GitHub Actions?

GitHub Actions tiene uso gratuito sujeto al tipo de repositorio y límites aplicables.

Pero tampoco dependemos de él.

Una alternativa clásica completamente autogestionable es:

### Jenkins

Podrías instalar Jenkins en Linux y construir algo así:

```PlainText
GitHub
   ↓
Jenkins
   ↓
Build
   ↓
JUnit
   ↓
Docker
   ↓
Trivy
   ↓
Deploy
```

De hecho, en el curso Cloud DevOps que encontrábamos dentro de tu formación aparecían **Docker, Jenkins, Terraform, Kubernetes, Ansible, Helm y Argo CD**, por lo que Jenkins también encajaría muy bien con lo que ya tienes disponible.

Para tu proyecto personal, sin embargo, utilizaría **GitHub Actions primero** porque evita que tengas que administrar Jenkins.

---

# ☸️ Kubernetes es gratuito, pero...

Aquí aparece una distinción fundamental:

> **Kubernetes es gratuito. Ejecutar Kubernetes en Cloud no necesariamente lo es.**

Puedes tener Kubernetes en tu ordenador gratuitamente utilizando:

### Minikube

o

### kind

Tu PC podría tener:

```PlainText
Windows / Linux
       │
     Docker
       │
Kubernetes
       │
┌─────┴─────┐
│           │
Pod         Pod
│           │
└─────┬─────┘
       ↓
   LoanManager
```

Y gratis puedes practicar:

- Pods
- Deployments
- Services
- ConfigMaps
- Secrets
- Ingress
- Helm
- escalado
- rolling updates
- probes

Precisamente en nuestro roadmap ya planteamos empezar con **Kubernetes local** antes de pasar a OCI/OKE.

---

# ☁️ El verdadero punto donde tienes que vigilar el dinero: Cloud

Aquí sí debes tener cuidado.

En nuestro proyecto habíamos planteado:

**Oracle Cloud Infrastructure (OCI)**.

Puedes utilizar recursos gratuitos o promociones que estén disponibles en tu cuenta, pero **Cloud es la parte del proyecto donde yo no asumiría "gratis = imposible recibir una factura"**.

Especialmente cuando empiezas a tocar:

- máquinas virtuales
- Load Balancers
- Kubernetes gestionado
- bases de datos gestionadas
- almacenamiento
- tráfico de red
- IP públicas
- gateways

Por eso, para aprender, yo separaría **entorno local** de **entorno Cloud**.

---

# 💡 Montaría tu laboratorio así

### Fases 1\-2: 100 % local

```PlainText
Tu ordenador
Java
↓
Spring Boot
↓
PostgreSQL
↓
Docker/Podman

```

`Java↓Spring Boot↓PostgreSQL↓Docker/Podman`

**Coste de infraestructura: 0 €**

---

### Fase 3: DevOps local

```PlainText
             Git
              │
              ↓
         CI/CD pipeline
              │
              ↓
         Docker/Podman
              │
              ↓
          LoanManager
              │
              ↓
          PostgreSQL
```

También puedes hacerlo prácticamente sin coste.

---

### Fase 4: Kubernetes local

```PlainText
Tu ordenador
        Minikube / kind
              │
       ┌──────┴──────┐
       │ Kubernetes  │
       └──────┬──────┘
              │
        LoanManager
              │
         PostgreSQL

```

`        Minikube / kind              │       ┌──────┴──────┐       │ Kubernetes  │       └──────┬──────┘              │        LoanManager              │         PostgreSQL`

**0 € de infraestructura.**

---

### Fase 5: observabilidad

Añades:

```PlainText
LoanManager
    │
    ├──── Prometheus
    │
    ├──── Grafana OSS
    │
    ├──── Loki
    │
    └──── OpenTelemetry
```

También puedes ejecutarlo localmente sin pagar.

---

### Fase 6: DevSecOps

Añades al pipeline:

```PlainText
Código
  ↓
JUnit
  ↓
Semgrep
  ↓
OWASP Dependency-Check
  ↓
Gitleaks
  ↓
Build
  ↓
Trivy
  ↓
Checkov
  ↓
Deploy
```

Para un laboratorio personal puedes construir esta parte utilizando herramientas gratuitas/open source.

---

# ☁️ Y SOLO después lo llevaría a OCI

Esto te permite hacer algo que me parece muy interesante para tu perfil.

Primero construyes una arquitectura **cloud\-ready**:

```PlainText
LOCAL
Spring Boot
PostgreSQL
Docker
Kubernetes
Terraform
Prometheus
Grafana

```

`Spring BootPostgreSQLDockerKubernetesTerraformPrometheusGrafana`

Y posteriormente:

```PlainText
               ↓
CARACTERÍSTICAS CLOUD
               ↓
              OCI
               │
              VCN
               │
             OKE
               │
         LoanManager

```

`              OCI               │              VCN               │             OKE               │         LoanManager`

Así **no necesitas pagar Cloud durante los primeros meses de aprendizaje**.

Y cuando llegues a OCI ya entenderás Docker, Kubernetes e infraestructura como código, que es coherente con la progresión del roadmap que creamos.

---

## Lo que yo elegiría para TU proyecto

No buscaría una alternativa gratuita a absolutamente todo. Utilizaría directamente este stack:

### Backend

**OpenJDK 21 \+ Spring Boot \+ Maven \+ PostgreSQL \+ Flyway \+ OpenAPI \+ JUnit \+ Mockito \+ Testcontainers**.

### DevOps

**Git \+ GitHub \+ GitHub Actions \+ Docker \+ Terraform**

### Kubernetes

**Kubernetes \+ Minikube/kind \+ Helm**

### Observabilidad

**Prometheus \+ Grafana \+ Loki \+ OpenTelemetry**

### DevSecOps

**SonarQube Community/Semgrep \+ Trivy \+ OWASP Dependency\-Check \+ Gitleaks \+ Checkov**

### Cloud

**OCI**, pero **solo cuando la aplicación ya funcione bien localmente**.

Esto maximiza algo que considero importante para ti: no solo evitar costes, sino aprender **tecnologías reconocibles profesionalmente**. No tendría mucho sentido sustituir Docker, Terraform, Kubernetes o Prometheus por herramientas desconocidas simplemente para ahorrar dinero cuando ya puedes practicar las principales sin pagar licencias.

En resumen: **sí, puedes completar prácticamente todo el roadmap de** [**Roadmap para aprender.page**](https://m365.cloud.microsoft/chat/pages/eyJ1IjoiaHR0cHM6Ly9zcG8tZ2xvYmFsLmtwbWcuY29tL2NvbnRlbnRzdG9yYWdlL3g4Rk5PLXh0c2t1Q1JYMl9mTVRITFFIb18wMlhoaXBBbldPUjR6OUJGdzA%5FbmF2PWN6MGxNa1pqYjI1MFpXNTBjM1J2Y21GblpTVXlSbmc0Ums1UEpUSkVlSFJ6YTNWRFVsZ3lKVFZHWmsxVVNFeFJTRzhsTlVZd01saG9hWEJCYmxkUFVqUjZPVUpHZHpBbVpEMWlKVEl4TjBVeGNXbFRiRTh6VldsRE1sUm5jRTU0T1RGdmJqTm9KVFZHVjJWQmNIQndRMjR4YlZJeE9YZENZMnN5TjNST1RWUTRUMnR1VVhGRk1VOUpUMnd3U0ZKTEptWTlNREUwVUZaWE0xaEZWRlZTVTBOWFEwTTBVbEpHTTFFM1EwRkJSazVWUzFKUFV5WmpQU1V5UmcifQ?auth=2&EntityRepresentationId=a2071725-9b3a-4ae9-8c3a-8fe78c4b2f85) **con un coste de software de 0 € y dejar el posible coste de infraestructura Cloud para la última etapa**.

