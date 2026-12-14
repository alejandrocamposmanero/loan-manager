Alejandro, para implementar **paginación y filtros en tu API LoanManager**, te recomiendo utilizar **Spring Data JPA**, concretamente:

- `Pageable`: para controlar la paginación y ordenación.
- `Page<T>`: para devolver los resultados y la información de paginación.
- `JpaSpecificationExecutor`: para construir filtros dinámicos que puedas combinar.

Es una solución que encaja con tu arquitectura de **Java 21 + Spring Boot 3 + PostgreSQL** y con los requisitos que ya definiste en [Arquitectura Inicial](https://m365.cloud.microsoft/chat/pages/eyJ1IjoiaHR0cHM6Ly9zcG8tZ2xvYmFsLmtwbWcuY29tL2NvbnRlbnRzdG9yYWdlL3g4Rk5PLXh0c2t1Q1JYMl9mTVRITFFIb18wMlhoaXBBbldPUjR6OUJGdzA%5FbmF2PWN6MGxNa1pqYjI1MFpXNTBjM1J2Y21GblpTVXlSbmc0Ums1UEpUSkVlSFJ6YTNWRFVsZ3lKVFZHWmsxVVNFeFJTRzhsTlVZd01saG9hWEJCYmxkUFVqUjZPVUpHZHpBbVpEMWlKVEl4TjBVeGNXbFRiRTh6VldsRE1sUm5jRTU0T1RGdmJqTm9KVFZHVjJWQmNIQndRMjR4YlZJeE9YZENZMnN5TjNST1RWUTRUMnR1VVhGRk1VOUpUMnd3U0ZKTEptWTlNREUwVUZaWE0xaEVTRlJHVjFnM1RGcFVTa3BHVEVKUVJVWXpOMHBOVURWTldpWmpQU1V5UmcifQ?auth=2&EntityRepresentationId=a05e6155-b02a-4a9c-b944-1eec935b1584) y [Casos de uso  endpoints](https://m365.cloud.microsoft/chat/pages/eyJ1IjoiaHR0cHM6Ly9zcG8tZ2xvYmFsLmtwbWcuY29tL2NvbnRlbnRzdG9yYWdlL3g4Rk5PLXh0c2t1Q1JYMl9mTVRITFFIb18wMlhoaXBBbldPUjR6OUJGdzA%5FbmF2PWN6MGxNa1pqYjI1MFpXNTBjM1J2Y21GblpTVXlSbmc0Ums1UEpUSkVlSFJ6YTNWRFVsZ3lKVFZHWmsxVVNFeFJTRzhsTlVZd01saG9hWEJCYmxkUFVqUjZPVUpHZHpBbVpEMWlKVEl4TjBVeGNXbFRiRTh6VldsRE1sUm5jRTU0T1RGdmJqTm9KVFZHVjJWQmNIQndRMjR4YlZJeE9YZENZMnN5TjNST1RWUTRUMnR1VVhGRk1VOUpUMnd3U0ZKTEptWTlNREUwVUZaWE0xaEhWRFpJUkZST1QwOU5TRkpFV2xGS1ZVeEJTVlJNTlRKQlVTWmpQU1V5UmcifQ?auth=2&EntityRepresentationId=e1236e58-8b26-4b4d-9a69-c0fbac5af22d). 【1-c91fb8】【2-958af8】

Vamos a verlo con un ejemplo práctico sobre tu módulo de clientes.

## 1. ¿Qué son la paginación y los filtros?

### Paginación

Imagina que tienes 10.000 clientes registrados.

Si llamas a:

```http
GET /api/v1/clientes
```

No es recomendable devolver los 10.000 registros de golpe.

Con paginación puedes solicitar:

```http
GET /api/v1/clientes?page=0&size=20
```

Esto significa:

| Parámetro | Significado |
|---|---|
| `page=0` | Primera página |
| `size=20` | Máximo de 20 clientes |
| `page=1` | Segunda página |
| `page=2` | Tercera página |

**Importante:** Spring Data empieza a contar las páginas desde cero.

### Filtros

Permiten recuperar únicamente los registros que cumplen determinadas condiciones.

Por ejemplo:

```http
GET /api/v1/clientes?nombre=Alejandro
```

Devuelve los clientes cuyo nombre coincida con el filtro.

También puedes combinar varios:

```http
GET /api/v1/clientes?nombre=Alejandro&estado=ACTIVO
```

Y combinar filtros, paginación y ordenación:

```http
GET /api/v1/clientes?nombre=Alejandro&estado=ACTIVO&page=0&size=10&sort=nombre,asc
```

# 2. Implementar la paginación con Spring Data JPA

Vamos a comenzar por la implementación más sencilla.

### Paso 1. Modificar el repositorio

En tu arquitectura tienes un repositorio JPA llamado `RepositorioClienteJpa`.

```java
public interface RepositorioClienteJpa
        extends JpaRepository<EntidadClienteJpa, UUID> {

}
```

**No necesitas añadir nada más para paginar.**

`JpaRepository` ya proporciona:

```java
Page<T> findAll(Pageable pageable);
```

Este método permite consultar los registros por páginas.

### Paso 2. Implementar la consulta en el servicio

Para simplificar el ejemplo, utilizaremos directamente el repositorio JPA.

```java
@Service
@RequiredArgsConstructor
public class ServicioConsultaCliente {

    private final RepositorioClienteJpa repositorio;

    public Page<EntidadClienteJpa> listarClientes(
            Pageable pageable) {

        return repositorio.findAll(pageable);
    }
}
```

¿Qué ocurre aquí?

1. El servicio recibe un objeto `Pageable`.
2. Llama al repositorio.
3. Spring Data genera la consulta paginada.
4. PostgreSQL devuelve los registros correspondientes.

No necesitas escribir manualmente `LIMIT` ni `OFFSET`.

### Paso 3. Modificar el controlador

```java
@RestController
@RequestMapping("/api/v1/clientes")
@RequiredArgsConstructor
public class ControladorCliente {

    private final ServicioConsultaCliente servicio;

    @GetMapping
    public Page<EntidadClienteJpa> listarClientes(
            @PageableDefault(
                size = 20,
                sort = "nombre",
                direction = Sort.Direction.ASC
            ) Pageable pageable) {

        return servicio.listarClientes(pageable);
    }
}
```

Ahora puedes llamar desde Postman:

```http
GET /api/v1/clientes?page=0&size=10
```

O solicitar los resultados ordenados:

```http
GET /api/v1/clientes?page=0&size=10&sort=apellidos,desc
```

**Nota:** este ejemplo devuelve entidades JPA para mostrar cómo funciona la paginación. En tu aplicación definitiva debes convertirlas a `RespuestaCliente`, porque tu arquitectura establece que no se expongan entidades de persistencia directamente. 【1-c91fb8】

# 3. Implementar filtros dinámicos

Ahora vamos a añadir filtros por:

- Nombre.
- Apellidos.
- Estado.

Aquí te recomiendo utilizar **Specifications**.

¿Por qué?

Porque permiten construir consultas dinámicas sin tener que crear un método diferente para cada combinación de filtros.

### Paso 1. Ampliar el repositorio

```java
public interface RepositorioClienteJpa
        extends JpaRepository<EntidadClienteJpa, UUID>,
                JpaSpecificationExecutor<EntidadClienteJpa> {

}
```

La novedad es:

```java
JpaSpecificationExecutor<EntidadClienteJpa>
```

Esto permite realizar consultas utilizando condiciones dinámicas.

### Paso 2. Crear las especificaciones

Puedes crear una clase llamada:

`EspecificacionesCliente.java`

```java
public class EspecificacionesCliente {

    public static Specification<EntidadClienteJpa> nombre(
            String nombre) {

        return (root, query, cb) -> {

            if (nombre == null || nombre.isBlank()) {
                return cb.conjunction();
            }

            return cb.like(
                cb.lower(root.get("nombre")),
                "%" + nombre.toLowerCase(Locale.ROOT) + "%"
            );
        };
    }

    public static Specification<EntidadClienteJpa> estado(
            EstadoCliente estado) {

        return (root, query, cb) -> {

            if (estado == null) {
                return cb.conjunction();
            }

            return cb.equal(root.get("estado"), estado);
        };
    }
}
```

Vamos a entenderlo.

`Specification` representa una condición que se aplicará a una consulta.

Por ejemplo:

```java
cb.equal(root.get("estado"), estado)
```

Equivale conceptualmente a:

```sql
WHERE estado = 'ACTIVO'
```

Mientras que:

```java
cb.like(
    cb.lower(root.get("nombre")),
    "%alejandro%"
)
```

Equivale aproximadamente a:

```sql
WHERE LOWER(nombre) LIKE '%alejandro%'
```

De esta manera, puedes buscar coincidencias parciales.

# 4. Combinar paginación y filtros

Ahora viene la parte interesante.

En el servicio:

```java
@Service
@RequiredArgsConstructor
public class ServicioConsultaCliente {

    private final RepositorioClienteJpa repositorio;

    public Page<EntidadClienteJpa> buscarClientes(
            String nombre,
            EstadoCliente estado,
            Pageable pageable) {

        Specification<EntidadClienteJpa> filtros =
                Specification
                    .where(EspecificacionesCliente.nombre(nombre))
                    .and(EspecificacionesCliente.estado(estado));

        return repositorio.findAll(filtros, pageable);
    }
}
```

Con esto puedes combinar las condiciones.

Si el usuario informa nombre y estado, se aplican ambas.

Si solamente informa el estado, se aplica ese filtro.

Si no informa ninguno, se devuelven todos los clientes, pero paginados.

### Controlador

```java
@GetMapping
public Page<EntidadClienteJpa> buscarClientes(

        @RequestParam(required = false)
        String nombre,

        @RequestParam(required = false)
        EstadoCliente estado,

        @PageableDefault(size = 20)
        Pageable pageable) {

    return servicio.buscarClientes(
        nombre,
        estado,
        pageable
    );
}
```

Ahora tu API permite:

**Buscar clientes activos:**

```http
GET /api/v1/clientes?estado=ACTIVO
```

**Buscar clientes por nombre:**

```http
GET /api/v1/clientes?nombre=Alejandro
```

**Buscar clientes activos por nombre y paginarlos:**

```http
GET /api/v1/clientes?nombre=Alejandro&estado=ACTIVO&page=0&size=10
```

Todo utilizando el mismo endpoint.

# 5. ¿Qué devuelve la API?

Spring Data devuelve un objeto `Page` con información adicional.

Una respuesta simplificada sería:

```json
{
  "content": [
    {
      "id": "550e8400-e29b-41d4-a716-446655440000",
      "nombre": "Alejandro",
      "apellidos": "Campos",
      "estado": "ACTIVO"
    }
  ],
  "totalElements": 125,
  "totalPages": 13,
  "size": 10,
  "number": 0,
  "first": true,
  "last": false
}
```

Los datos son ilustrativos.

| Campo | Significado |
|---|---|
| `content` | Clientes recuperados |
| `totalElements` | Total de clientes que cumplen los filtros |
| `totalPages` | Número de páginas |
| `size` | Tamaño solicitado |
| `number` | Página actual |
| `first` | Indica si es la primera |
| `last` | Indica si es la última |

Esta información será especialmente útil cuando desarrolles el frontend con React.

# 6. ¿Cómo lo integraría en tu arquitectura LoanManager?

Aquí haría una pequeña mejora respecto al ejemplo anterior.

Tu arquitectura está organizada en cuatro capas:

| Capa | Responsabilidad |
|---|---|
| **API** | Recibir filtros, paginación y devolver DTO |
| **Aplicación** | Coordinar la búsqueda de clientes |
| **Dominio** | Definir criterios y contratos de consulta cuando corresponda |
| **Infraestructura** | Ejecutar consultas mediante Spring Data JPA |

Esta separación está contemplada en [Arquitectura Inicial](https://m365.cloud.microsoft/chat/pages/eyJ1IjoiaHR0cHM6Ly9zcG8tZ2xvYmFsLmtwbWcuY29tL2NvbnRlbnRzdG9yYWdlL3g4Rk5PLXh0c2t1Q1JYMl9mTVRITFFIb18wMlhoaXBBbldPUjR6OUJGdzA%5FbmF2PWN6MGxNa1pqYjI1MFpXNTBjM1J2Y21GblpTVXlSbmc0Ums1UEpUSkVlSFJ6YTNWRFVsZ3lKVFZHWmsxVVNFeFJTRzhsTlVZd01saG9hWEJCYmxkUFVqUjZPVUpHZHpBbVpEMWlKVEl4TjBVeGNXbFRiRTh6VldsRE1sUm5jRTU0T1RGdmJqTm9KVFZHVjJWQmNIQndRMjR4YlZJeE9YZENZMnN5TjNST1RWUTRUMnR1VVhGRk1VOUpUMnd3U0ZKTEptWTlNREUwVUZaWE0xaEVTRlJHVjFnM1RGcFVTa3BHVEVKUVJVWXpOMHBOVURWTldpWmpQU1V5UmcifQ?auth=2&EntityRepresentationId=a05e6155-b02a-4a9c-b944-1eec935b1584). 【1-c91fb8】

Por tanto, en tu implementación definitiva:

1. `ControladorCliente` recibe los parámetros.
2. `BuscarClientesCasoUso` coordina la búsqueda.
3. `AdaptadorRepositorioCliente` ejecuta la consulta mediante `RepositorioClienteJpa`.
4. Los resultados se convierten a `RespuestaCliente`.
5. El controlador devuelve un DTO paginado.

**No devolvería directamente** `Page<EntidadClienteJpa>`, sino un DTO con los clientes y los metadatos de paginación.

Por ejemplo, para transformar una página de entidades en DTO:

```java
Page<RespuestaCliente> resultado =
        repositorio.findAll(filtros, pageable)
                .map(mapeador::aRespuesta);
```

Aquí `mapeador::aRespuesta` representa un método que debes implementar para convertir cada entidad JPA en su DTO.

## 7. Recomendaciones importantes

Antes de dar la funcionalidad por terminada, incorporaría estas medidas:

- **Limitar** `size`: por ejemplo, a un máximo de 100 registros por petición.
- **Validar** `page`: no permitir valores negativos.
- **Restringir los campos de ordenación**: admitir únicamente campos conocidos, como `nombre`, `apellidos` o `fechaCreacion`.
- **Ordenación estable**: añadir `id` como segundo criterio para evitar resultados ambiguos entre páginas.
- **Filtrar en PostgreSQL**: no recuperar todos los clientes para filtrarlos posteriormente en Java.
- **Crear pruebas de integración**: comprobar filtros combinados, páginas vacías y ordenación.
- **Evitar consultas excesivamente costosas**: las búsquedas `LIKE '%texto%'` pueden requerir optimizaciones e índices específicos cuando crezcan los datos.

## 8. ¿Qué te recomiendo implementar primero?

Para tu proyecto seguiría este orden:

1. **Paginación de clientes** con `Pageable`.
2. **Ordenación** por nombre y fecha de creación.
3. **Filtros sencillos** por nombre, documento y estado.
4. **Specifications** para combinar varios filtros.
5. **DTO de respuesta paginada** para mantener separadas API y persistencia.
6. Reutilizar el mismo patrón en préstamos, cuotas y pagos.

De hecho, en [Casos de uso  endpoints](https://m365.cloud.microsoft/chat/pages/eyJ1IjoiaHR0cHM6Ly9zcG8tZ2xvYmFsLmtwbWcuY29tL2NvbnRlbnRzdG9yYWdlL3g4Rk5PLXh0c2t1Q1JYMl9mTVRITFFIb18wMlhoaXBBbldPUjR6OUJGdzA%5FbmF2PWN6MGxNa1pqYjI1MFpXNTBjM1J2Y21GblpTVXlSbmc0Ums1UEpUSkVlSFJ6YTNWRFVsZ3lKVFZHWmsxVVNFeFJTRzhsTlVZd01saG9hWEJCYmxkUFVqUjZPVUpHZHpBbVpEMWlKVEl4TjBVeGNXbFRiRTh6VldsRE1sUm5jRTU0T1RGdmJqTm9KVFZHVjJWQmNIQndRMjR4YlZJeE9YZENZMnN5TjNST1RWUTRUMnR1VVhGRk1VOUpUMnd3U0ZKTEptWTlNREUwVUZaWE0xaEhWRFpJUkZST1QwOU5TRkpFV2xGS1ZVeEJTVlJNTlRKQlVTWmpQU1V5UmcifQ?auth=2&EntityRepresentationId=e1236e58-8b26-4b4d-9a69-c0fbac5af22d) ya habías definido expresamente una consulta como:

```http
GET /api/v1/clientes?nombre=Juan&page=0&size=20
```

Así que esta implementación encaja directamente con la historia de usuario **HU-02: Consultar y buscar clientes**. 【2-958af8】

**Mi recomendación:** empieza implementando únicamente la paginación con `Pageable` y `Page`. Cuando funcione correctamente, añade los filtros mediante `Specification`. Así podrás comprender cada parte por separado y mantener tu arquitectura limpia.
