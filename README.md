# Loan Manager

API REST para la gestión de clientes y préstamos, construida con **Java y Spring Boot**,
siguiendo una **arquitectura hexagonal** (api, aplicación, dominio, infraestructura).

## Tecnologías

- Java + Spring Boot
- Spring Data JPA / Hibernate
- PostgreSQL
- Flyway (migraciones de base de datos)
- Maven

## Arquitectura

Cada módulo se organiza en capas:

- **api**: DTOs de petición y respuesta.
- **aplicacion**: casos de uso.
- **dominio**: entidades de negocio e interfaces de repositorio.
- **infraestructura**: controladores REST y persistencia con JPA.

## Funcionalidades

- Crear clientes
- Consultar clientes (listado y por id)
- Actualizar datos de un cliente
- Dar de alta y de baja a un cliente
- Control de concurrencia optimista mediante versionado

## Endpoints

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/v1/clientes` | Crear cliente |
| GET | `/api/v1/clientes` | Listar clientes |
| GET | `/api/v1/clientes/{id}` | Obtener cliente por id |
| PATCH | `/api/v1/clientes/{id}` | Actualizar datos |
| PATCH | `/api/v1/clientes/{id}/alta` | Dar de alta |
| PATCH | `/api/v1/clientes/{id}/baja` | Dar de baja |

## Puesta en marcha

1. Crear una base de datos PostgreSQL.
2. Configurar `application-local.yml` con la URL, usuario y contraseña.
3. Ejecutar:

   ```bash
   ./mvnw spring-boot:run
   ```

La API quedará disponible en `http://localhost:8080`.