# LoanManager: Casos de uso, endpoints REST e historias de usuario

Alejandro, vamos a transformar la especificación funcional de LoanManager en un **backlog de desarrollo organizado por prioridades**, que puedas utilizar directamente para implementar tu aplicación con Java, Spring Boot y PostgreSQL.

Partimos de Requisitos Funcionales de Loan Manager, Arquitectura Inicial y Punto de partida app. Mantendremos los nombres del dominio y los endpoints en español, como habíamos acordado.

El resultado tendrá cuatro elementos:

1.  **Casos de uso:** qué operaciones debe realizar el sistema.

2.  **Endpoints REST:** cómo exponer esas operaciones.

3.  **Historias de usuario:** qué necesita cada usuario y para qué.

4.  **Criterios de aceptación:** condiciones verificables que determinan cuándo una funcionalidad está terminada.

# 1. Priorización del desarrollo

Propongo dividir LoanManager en tres entregas.

| Entrega   | Objetivo                  | Funcionalidades                                                      |
|-----------|---------------------------|----------------------------------------------------------------------|
| **MVP 1** | Núcleo bancario           | Clientes, simulaciones, solicitudes, aprobación, activación y cuotas |
| **MVP 2** | Gestión económica         | Autenticación, pagos, impagos, liquidaciones y auditoría             |
| **MVP 3** | Funcionalidades avanzadas | Amortización anticipada, reversión de pagos, dashboard y exposición  |

La prioridad seguirá siendo construir primero una API funcional, sin depender inicialmente de React, Kubernetes o Cloud.

### Convenciones

- **P0:** imprescindible para el primer MVP.

- **P1:** necesario para completar la gestión operativa.

- **P2:** ampliación posterior.

Las historias utilizarán el formato:

> Como **\[rol\]**, quiero **\[funcionalidad\]**, para **\[beneficio\]**.

Los criterios de aceptación se expresarán mediante condiciones verificables.

# 2. Catálogo de casos de uso prioritarios

Un caso de uso describe una interacción entre un actor y la aplicación para conseguir un resultado.

Por ejemplo, **CrearClienteCasoUso** no significa simplemente insertar una fila en PostgreSQL. Implica validar los datos, comprobar duplicados, crear el cliente y devolver el resultado.

## 2.1. Casos de uso P0

| ID    | Caso de uso                    | Actor             | Requisito |
|-------|--------------------------------|-------------------|-----------|
| CU-01 | Crear cliente                  | Gestor            | RF-01     |
| CU-02 | Consultar cliente              | Gestor / Consulta | RF-01     |
| CU-03 | Buscar clientes                | Gestor / Consulta | RF-01     |
| CU-04 | Modificar cliente              | Gestor            | RF-01     |
| CU-05 | Desactivar cliente             | Gestor            | RF-01     |
| CU-06 | Simular préstamo               | Gestor            | RF-02     |
| CU-07 | Crear solicitud de préstamo    | Gestor            | RF-03     |
| CU-08 | Enviar solicitud a aprobación  | Gestor            | RF-03     |
| CU-09 | Aprobar o rechazar solicitud   | Gestor autorizado | RF-03     |
| CU-10 | Formalizar préstamo            | Gestor            | RF-04     |
| CU-11 | Activar préstamo               | Gestor            | RF-04     |
| CU-12 | Consultar préstamo             | Gestor / Consulta | RF-03     |
| CU-13 | Consultar plan de amortización | Gestor / Consulta | RF-05     |

## 2.2. Casos de uso P1

| ID    | Caso de uso                   | Actor              | Requisito |
|-------|-------------------------------|--------------------|-----------|
| CU-14 | Iniciar sesión                | Usuario            | RF-10     |
| CU-15 | Gestionar permisos            | Administrador      | RF-10     |
| CU-16 | Registrar pago                | Gestor             | RF-06     |
| CU-17 | Aplicar pago parcial          | Gestor             | RF-06     |
| CU-18 | Consultar pagos               | Gestor / Consulta  | RF-06     |
| CU-19 | Detectar cuotas vencidas      | Sistema            | RF-08     |
| CU-20 | Consultar impagos             | Gestor / Consulta  | RF-08     |
| CU-21 | Regularizar impago            | Gestor             | RF-08     |
| CU-22 | Finalizar préstamo amortizado | Sistema            | RF-09     |
| CU-23 | Consultar auditoría           | Usuario autorizado | RF-11     |
| CU-24 | Consultar movimientos         | Gestor / Consulta  | RF-15     |

## 2.3. Casos de uso P2

| ID    | Caso de uso                     | Actor             | Requisito |
|-------|---------------------------------|-------------------|-----------|
| CU-25 | Amortizar anticipadamente       | Gestor            | RF-07     |
| CU-26 | Cancelar anticipadamente        | Gestor            | RF-09     |
| CU-27 | Revertir pago                   | Gestor autorizado | RF-14     |
| CU-28 | Consultar indicadores           | Gestor / Consulta | RF-12     |
| CU-29 | Consultar exposición crediticia | Sistema externo   | RF-13     |
| CU-30 | Consultar deuda histórica       | Gestor / Consulta | RF-16     |

# 3. Endpoints REST prioritarios

Mantendremos el prefijo:

/api/v1

Los endpoints que siguen constituyen una **propuesta de contrato REST**. Algunos ya estaban definidos en la arquitectura y otros los incorporamos para cubrir los casos de uso de la especificación.

## 3.1. Clientes

| Método | Endpoint                     | Funcionalidad            | Prioridad |
|--------|------------------------------|--------------------------|-----------|
| POST   | /api/v1/clientes             | Crear cliente            | P0        |
| GET    | /api/v1/clientes/{id}        | Consultar cliente        | P0        |
| GET    | /api/v1/clientes             | Buscar y listar clientes | P0        |
| PUT    | /api/v1/clientes/{id}        | Modificar cliente        | P0        |
| PATCH  | /api/v1/clientes/{id}/estado | Activar o desactivar     | P0        |

## 3.2. Simulaciones y préstamos

| Método | Endpoint                                | Funcionalidad                | Prioridad |
|--------|-----------------------------------------|------------------------------|-----------|
| POST   | /api/v1/simulaciones-prestamo           | Simular préstamo             | P0        |
| POST   | /api/v1/prestamos                       | Crear solicitud              | P0        |
| GET    | /api/v1/prestamos                       | Listar préstamos             | P0        |
| GET    | /api/v1/prestamos/{id}                  | Consultar préstamo           | P0        |
| POST   | /api/v1/prestamos/{id}/envio-aprobacion | Enviar a aprobación          | P0        |
| POST   | /api/v1/prestamos/{id}/aprobacion       | Aprobar o rechazar           | P0        |
| POST   | /api/v1/prestamos/{id}/formalizacion    | Formalizar                   | P0        |
| POST   | /api/v1/prestamos/{id}/activacion       | Activar                      | P0        |
| GET    | /api/v1/prestamos/{id}/cuotas           | Consultar cuotas             | P0        |
| GET    | /api/v1/prestamos/{id}/saldo            | Consultar posición económica | P0        |

## 3.3. Seguridad

| Método | Endpoint                       | Funcionalidad                 | Prioridad |
|--------|--------------------------------|-------------------------------|-----------|
| POST   | /api/v1/auth/login             | Iniciar sesión                | P1        |
| POST   | /api/v1/auth/logout            | Cerrar sesión                 | P1        |
| GET    | /api/v1/usuarios/me            | Consultar usuario autenticado | P1        |
| PATCH  | /api/v1/usuarios/me/contrasena | Cambiar contraseña            | P1        |
| POST   | /api/v1/usuarios               | Crear usuario                 | P1        |
| PATCH  | /api/v1/usuarios/{id}/roles    | Modificar roles               | P1        |

## 3.4. Pagos e impagos

| Método | Endpoint                           | Funcionalidad             | Prioridad |
|--------|------------------------------------|---------------------------|-----------|
| POST   | /api/v1/prestamos/{id}/pagos       | Registrar pago            | P1        |
| GET    | /api/v1/prestamos/{id}/pagos       | Consultar pagos           | P1        |
| GET    | /api/v1/prestamos/{id}/impagos     | Consultar impagos         | P1        |
| GET    | /api/v1/cuotas?vencida=true        | Consultar cuotas vencidas | P1        |
| GET    | /api/v1/prestamos/{id}/movimientos | Consultar movimientos     | P1        |
| GET    | /api/v1/prestamos/{id}/auditoria   | Consultar auditoría       | P1        |

La regularización de impagos se realizará inicialmente mediante el endpoint de pagos, sin crear una operación económica duplicada.

## 3.5. Operaciones avanzadas

| Método | Endpoint                                                   | Funcionalidad                | Prioridad |
|--------|------------------------------------------------------------|------------------------------|-----------|
| POST   | /api/v1/prestamos/{id}/amortizaciones-anticipadas          | Amortización parcial         | P2        |
| POST   | /api/v1/prestamos/{id}/cancelacion-anticipada              | Liquidación anticipada total | P2        |
| POST   | /api/v1/pagos/{id}/reversiones                             | Revertir pago                | P2        |
| GET    | /api/v1/dashboard/resumen                                  | Indicadores de cartera       | P2        |
| GET    | /api/v1/clientes/{id}/exposiciones                         | Exposición crediticia        | P2        |
| GET    | /api/v1/prestamos/{id}/posicion-historica?fecha=2027-03-01 | Consultar posición histórica | P2        |

# 4. Historias de usuario y criterios de aceptación: MVP 1

## HU-01. Crear cliente

**Prioridad:** P0

**Caso de uso:** CU-01

**Requisito:** RF-01.01

**Endpoint:** POST /api/v1/clientes

### Historia de usuario

Como **gestor bancario**, quiero registrar nuevos clientes con sus datos identificativos y de contacto, para poder asociarles solicitudes y préstamos.

### Precondiciones

- El usuario dispone de permisos de creación.

- El documento del cliente cumple las reglas de validación.

- No existe otro cliente con el mismo documento normalizado.

### Flujo principal

1.  El gestor introduce los datos del cliente.

2.  El sistema valida los campos obligatorios.

3.  Normaliza el documento.

4.  Comprueba que no existe un cliente duplicado.

5.  Genera un UUID.

6.  Crea el cliente en estado ACTIVO.

7.  Guarda el registro.

8.  Devuelve los datos del cliente creado.

### Petición REST

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<tbody>
<tr class="odd">
<td><p>1 POST /api/v1/clientes</p>
<p>2 Content-Type: application/json</p></td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<tbody>
<tr class="odd">
<td><p>1 {</p>
<p>2   "nombre": "Juan",</p>
<p>3   "apellidos": "García",</p>
<p>4   "tipoDocumento": "DNI",</p>
<p>5   "numeroDocumento": "12345678Z",</p>
<p>6   "email": "juan@example.com",</p>
<p>7   "telefono": "600123456"</p>
<p>8 }</p></td>
</tr>
</tbody>
</table>

### Respuesta esperada

**HTTP 201 Created**

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<tbody>
<tr class="odd">
<td><p>1 {</p>
<p>2   "id": "550e8400-e29b-41d4-a716-446655440000",</p>
<p>3   "nombre": "Juan",</p>
<p>4   "apellidos": "García",</p>
<p>5   "tipoDocumento": "DNI",</p>
<p>6   "numeroDocumento": "12345678Z",</p>
<p>7   "estado": "ACTIVO"</p>
<p>8 }</p></td>
</tr>
</tbody>
</table>

### Criterios de aceptación

**CA-01. Alta correcta**

- **Dado** un cliente cuyos datos son válidos y cuyo documento no existe.

- **Cuando** el gestor solicita su creación.

- **Entonces** el sistema registra el cliente y devuelve HTTP 201 con su identificador.

**CA-02. Documento duplicado**

- **Dado** un cliente existente con el mismo documento normalizado.

- **Cuando** se intenta registrar otro cliente.

- **Entonces** el sistema rechaza la operación con HTTP 409 y no crea ningún registro.

**CA-03. Datos obligatorios**

- **Dado** que falta el nombre, los apellidos o el documento.

- **Cuando** se envía la petición.

- **Entonces** el sistema devuelve HTTP 400 indicando los campos incorrectos.

**CA-04. Estado inicial**

- **Dado** un alta válida.

- **Cuando** se crea el cliente.

- **Entonces** su estado inicial es ACTIVO.

**CA-05. Persistencia**

- **Dado** un cliente creado correctamente.

- **Cuando** se consulta posteriormente mediante su identificador.

- **Entonces** se recuperan los datos almacenados.

## HU-02. Consultar y buscar clientes

**Prioridad:** P0

**Casos de uso:** CU-02 y CU-03

**Requisito:** RF-01.02

### Historia de usuario

Como **gestor bancario**, quiero consultar y buscar clientes por sus datos identificativos, para localizar rápidamente sus fichas y operaciones asociadas.

### Endpoints

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<tbody>
<tr class="odd">
<td><p>1 GET /api/v1/clientes/{id}</p>
<p>2 GET /api/v1/clientes?documento=12345678Z</p>
<p>3 GET /api/v1/clientes?nombre=Juan&amp;page=0&amp;size=20</p></td>
</tr>
</tbody>
</table>

### Criterios de aceptación

**CA-01. Consulta por identificador**

- Dado un cliente existente.

- Cuando se consulta mediante su UUID.

- Entonces se devuelve HTTP 200 con sus datos.

**CA-02. Cliente inexistente**

- Dado un identificador que no corresponde a ningún cliente.

- Cuando se realiza la consulta.

- Entonces se devuelve HTTP 404.

**CA-03. Búsqueda**

- Dado un conjunto de clientes registrados.

- Cuando se filtra por documento o nombre.

- Entonces se devuelven únicamente los registros que cumplen los filtros.

**CA-04. Paginación**

- Dado un listado de clientes.

- Cuando se solicita una página.

- Entonces el sistema devuelve los registros correspondientes y la información de paginación.

**CA-05. Préstamos asociados**

- Dado un cliente con préstamos.

- Cuando se consulta su detalle.

- Entonces puede accederse a sus operaciones asociadas mediante una consulta específica.

## HU-03. Modificar y desactivar clientes

**Prioridad:** P0

**Casos de uso:** CU-04 y CU-05

**Requisitos:** RF-01.03 y RF-01.04

### Historia de usuario

Como **gestor bancario**, quiero modificar los datos de contacto y desactivar clientes que ya no mantengan operaciones pendientes, para conservar la información actualizada.

### Endpoints

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<tbody>
<tr class="odd">
<td><p>1 PUT /api/v1/clientes/{id}</p>
<p>2 PATCH /api/v1/clientes/{id}/estado</p></td>
</tr>
</tbody>
</table>

### Criterios de aceptación

**CA-01. Modificación válida**

- Dado un cliente existente.

- Cuando se modifican sus datos permitidos.

- Entonces los cambios quedan guardados.

**CA-02. Integridad financiera**

- Dado un cliente con préstamos asociados.

- Cuando se modifica su teléfono o email.

- Entonces los préstamos y movimientos económicos permanecen inalterados.

**CA-03. Desactivación válida**

- Dado un cliente sin préstamos activos ni deudas pendientes.

- Cuando se solicita su desactivación.

- Entonces pasa a INACTIVO.

**CA-04. Desactivación no permitida**

- Dado un cliente con un préstamo activo.

- Cuando se intenta desactivarlo.

- Entonces el sistema devuelve HTTP 409.

**CA-05. Conservación histórica**

- Dado un cliente desactivado.

- Cuando se consultan sus operaciones históricas.

- Entonces siguen estando disponibles.

# 5. HU-04. Simular préstamo

**Prioridad:** P0

**Caso de uso:** CU-06

**Requisito:** RF-02

**Endpoint:** POST /api/v1/simulaciones-prestamo

### Historia de usuario

Como **gestor bancario**, quiero simular las condiciones económicas de un préstamo, para conocer las cuotas, intereses y calendario de devolución antes de registrar una solicitud.

### Precondiciones

- Capital positivo.

- Plazo superior a cero.

- Tipo de interés válido.

- Sistema de amortización FRANCES.

- Periodicidad MENSUAL.

### Flujo principal

1.  El gestor introduce capital, TIN, plazo y fecha del primer vencimiento.

2.  El sistema valida los parámetros.

3.  Calcula el tipo periódico.

4.  Calcula la cuota francesa.

5.  Genera el calendario de vencimientos.

6.  Calcula principal e intereses de cada cuota.

7.  Ajusta la última cuota cuando corresponda.

8.  Devuelve el plan de amortización.

### Petición

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<tbody>
<tr class="odd">
<td><p>1 {</p>
<p>2   "capital": 1200.00,</p>
<p>3   "tipoInteresAnual": 12.00,</p>
<p>4   "plazoMeses": 12,</p>
<p>5   "fechaPrimerVencimiento": "2027-01-01",</p>
<p>6   "periodicidad": "MENSUAL",</p>
<p>7   "sistemaAmortizacion": "FRANCES"</p>
<p>8 }</p></td>
</tr>
</tbody>
</table>

### Respuesta esperada

**HTTP 200 OK**

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<tbody>
<tr class="odd">
<td><p>1 {</p>
<p>2   "capitalInicial": 1200.00,</p>
<p>3   "moneda": "EUR",</p>
<p>4   "tipoInteresAnual": 12.00,</p>
<p>5   "plazoMeses": 12,</p>
<p>6   "cuotaPeriodicaAproximada": 106.62,</p>
<p>7   "cuotas": [</p>
<p>8     {</p>
<p>9       "numero": 1,</p>
<p>10       "fechaVencimiento": "2027-01-01",</p>
<p>11       "principal": 94.62,</p>
<p>12       "intereses": 12.00,</p>
<p>13       "importeTotal": 106.62,</p>
<p>14       "capitalPendiente": 1105.38</p>
<p>15     }</p>
<p>16   ]</p>
<p>17 }</p></td>
</tr>
</tbody>
</table>

La respuesta está abreviada para mostrar su estructura. La implementación devolverá todas las cuotas y los totales calculados.

### Criterios de aceptación

**CA-01. Simulación válida**

- Dado un capital positivo, un TIN válido y un plazo superior a cero.

- Cuando se solicita una simulación.

- Entonces se devuelve el plan de amortización correspondiente.

**CA-02. Número de cuotas**

- Dado un préstamo de 36 meses con periodicidad mensual.

- Cuando se genera el plan.

- Entonces contiene exactamente 36 cuotas.

**CA-03. Cuadre del principal**

- Dado un plan de amortización completo.

- Cuando se suman los importes de principal de todas las cuotas.

- Entonces el resultado coincide con el capital inicial.

**CA-04. Capital final**

- Dado un plan generado correctamente.

- Cuando se consulta la última cuota.

- Entonces el capital pendiente final es 0,00 €.

**CA-05. Tipo de interés cero**

- Dado un préstamo con TIN del 0 %.

- Cuando se calcula el plan.

- Entonces el principal se distribuye entre las cuotas sin generar intereses.

**CA-06. Datos inválidos**

- Dado un capital negativo o un plazo igual a cero.

- Cuando se solicita la simulación.

- Entonces se devuelve HTTP 400.

**CA-07. Sin persistencia**

- Dada una simulación correcta.

- Cuando finaliza el cálculo.

- Entonces no se crea ningún préstamo ni deuda en PostgreSQL.

**CA-08. Redondeo**

- Dado un cálculo que genera diferencias de céntimos.

- Cuando se construye el plan.

- Entonces se aplica la política HALF_EVEN y se ajusta la última cuota para cuadrar el principal.

# 6. HU-05. Crear solicitud de préstamo

**Prioridad:** P0

**Caso de uso:** CU-07

**Requisito:** RF-03

**Endpoint:** POST /api/v1/prestamos

### Historia de usuario

Como **gestor bancario**, quiero registrar una solicitud de préstamo para un cliente, para iniciar el proceso de concesión de financiación.

### Flujo principal

1.  El gestor selecciona un cliente.

2.  Introduce las condiciones solicitadas.

3.  El sistema comprueba que el cliente existe.

4.  Verifica que está activo.

5.  Valida las condiciones financieras.

6.  Crea la solicitud en BORRADOR.

7.  Genera un identificador de operación.

8.  Guarda la solicitud.

### Petición

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<tbody>
<tr class="odd">
<td><p>1 {</p>
<p>2   "clienteId": "550e8400-e29b-41d4-a716-446655440000",</p>
<p>3   "capitalInicial": 10000.00,</p>
<p>4   "tipoInteresAnual": 4.00,</p>
<p>5   "plazoMeses": 36,</p>
<p>6   "fechaPrimerVencimiento": "2027-01-01",</p>
<p>7   "periodicidad": "MENSUAL",</p>
<p>8   "sistemaAmortizacion": "FRANCES",</p>
<p>9   "finalidad": "COMPRA_VEHICULO"</p>
<p>10 }</p></td>
</tr>
</tbody>
</table>

### Respuesta esperada

**HTTP 201 Created**

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<tbody>
<tr class="odd">
<td><p>1 {</p>
<p>2   "id": "a6d7c2f1-9b11-4a33-9f65-20f24aef6c01",</p>
<p>3   "numeroPrestamo": "PRESTAMO-000001",</p>
<p>4   "clienteId": "550e8400-e29b-41d4-a716-446655440000",</p>
<p>5   "capitalSolicitado": 10000.00,</p>
<p>6   "estado": "BORRADOR"</p>
<p>7 }</p></td>
</tr>
</tbody>
</table>

### Criterios de aceptación

**CA-01. Creación válida**

- Dado un cliente activo y unas condiciones financieras válidas.

- Cuando se registra una solicitud.

- Entonces se crea en estado BORRADOR.

**CA-02. Cliente inexistente**

- Dado un identificador de cliente inexistente.

- Cuando se intenta crear la solicitud.

- Entonces se devuelve HTTP 404.

**CA-03. Cliente inactivo**

- Dado un cliente INACTIVO.

- Cuando se intenta solicitar financiación.

- Entonces se devuelve HTTP 409.

**CA-04. Validación económica**

- Dado un capital negativo o un plazo inválido.

- Cuando se crea la solicitud.

- Entonces se rechaza con HTTP 400.

**CA-05. Sin deuda efectiva**

- Dada una solicitud recién creada.

- Cuando se consulta su posición económica.

- Entonces no existe capital desembolsado ni deuda exigible.

**CA-06. Identificación única**

- Dadas dos solicitudes diferentes.

- Cuando se crean correctamente.

- Entonces reciben identificadores únicos.

# 7. HU-06. Enviar, aprobar o rechazar solicitudes

**Prioridad:** P0

**Casos de uso:** CU-08 y CU-09

**Requisito:** RF-03

### Historia de usuario

Como **gestor autorizado**, quiero revisar y resolver solicitudes de préstamo, para controlar qué operaciones pueden formalizarse.

### Endpoints

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<tbody>
<tr class="odd">
<td><p>1 POST /api/v1/prestamos/{id}/envio-aprobacion</p>
<p>2 POST /api/v1/prestamos/{id}/aprobacion</p></td>
</tr>
</tbody>
</table>

### Ejemplo de aprobación

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<tbody>
<tr class="odd">
<td><p>1 {</p>
<p>2   "decision": "APROBAR",</p>
<p>3   "observaciones": "Solicitud aprobada"</p>
<p>4 }</p></td>
</tr>
</tbody>
</table>

### Ejemplo de rechazo

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<tbody>
<tr class="odd">
<td><p>1 {</p>
<p>2   "decision": "RECHAZAR",</p>
<p>3   "observaciones": "Condiciones no aceptadas"</p>
<p>4 }</p></td>
</tr>
</tbody>
</table>

### Criterios de aceptación

**CA-01. Envío a aprobación**

- Dada una solicitud en BORRADOR.

- Cuando se envía a aprobación.

- Entonces pasa a PENDIENTE_APROBACION.

**CA-02. Aprobación correcta**

- Dada una solicitud PENDIENTE_APROBACION.

- Cuando un usuario autorizado la aprueba.

- Entonces pasa a APROBADO.

**CA-03. Rechazo correcto**

- Dada una solicitud PENDIENTE_APROBACION.

- Cuando se rechaza indicando un motivo.

- Entonces pasa a RECHAZADO.

**CA-04. Transición inválida**

- Dada una solicitud RECHAZADA.

- Cuando se intenta aprobar directamente.

- Entonces se devuelve HTTP 409.

**CA-05. Auditoría**

- Dada una decisión de aprobación o rechazo.

- Cuando se registra correctamente.

- Entonces se conserva el usuario, la fecha, la decisión y las observaciones.

**CA-06. Bloqueo de condiciones**

- Dada una solicitud pendiente de aprobación.

- Cuando se intenta modificar directamente su capital o tipo de interés.

- Entonces el sistema rechaza la modificación ordinaria.

# 8. HU-07. Formalizar y activar préstamo

**Prioridad:** P0

**Casos de uso:** CU-10 y CU-11

**Requisito:** RF-04

### Historia de usuario

Como **gestor bancario**, quiero formalizar y activar un préstamo aprobado, para registrar sus condiciones definitivas, el desembolso y las obligaciones de devolución.

### Endpoints

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<tbody>
<tr class="odd">
<td><p>1 POST /api/v1/prestamos/{id}/formalizacion</p>
<p>2 POST /api/v1/prestamos/{id}/activacion</p></td>
</tr>
</tbody>
</table>

### Formalización

La petición registrará:

- Fecha de formalización.

- Condiciones definitivas.

- Referencia contractual.

### Activación

La activación registrará:

- Fecha efectiva.

- Referencia del desembolso simulado.

- Generación del plan de amortización.

### Criterios de aceptación

**CA-01. Formalización válida**

- Dado un préstamo APROBADO.

- Cuando se formaliza con todos los datos obligatorios.

- Entonces quedan registradas sus condiciones contractuales.

**CA-02. Activación válida**

- Dado un préstamo aprobado y formalizado.

- Cuando se registra correctamente su desembolso simulado.

- Entonces pasa a ACTIVO.

**CA-03. Generación de cuotas**

- Dado un préstamo de 36 meses.

- Cuando se activa.

- Entonces se generan y guardan las 36 cuotas previstas.

**CA-04. Capital pendiente inicial**

- Dado un préstamo de 10.000 €.

- Cuando se activa.

- Entonces su capital pendiente inicial es 10.000 €.

**CA-05. Activación duplicada**

- Dado un préstamo ACTIVO.

- Cuando se solicita nuevamente su activación.

- Entonces se devuelve HTTP 409 y no se duplica el desembolso.

**CA-06. Consistencia transaccional**

- Dado un error al guardar alguna cuota.

- Cuando se intenta activar el préstamo.

- Entonces se revierte toda la activación.

**CA-07. Solicitud rechazada**

- Dada una solicitud RECHAZADA.

- Cuando se intenta activarla.

- Entonces se rechaza la operación.

# 9. HU-08. Consultar préstamo y plan de amortización

**Prioridad:** P0

**Casos de uso:** CU-12 y CU-13

**Requisito:** RF-05

### Historia de usuario

Como **gestor bancario**, quiero consultar las condiciones y cuotas de un préstamo, para conocer su calendario de devolución y situación económica.

### Endpoints

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<tbody>
<tr class="odd">
<td><p>1 GET /api/v1/prestamos/{id}</p>
<p>2 GET /api/v1/prestamos/{id}/cuotas</p>
<p>3 GET /api/v1/prestamos/{id}/saldo</p></td>
</tr>
</tbody>
</table>

### Criterios de aceptación

**CA-01. Consulta del préstamo**

- Dado un préstamo existente.

- Cuando se consulta.

- Entonces se muestran sus condiciones, estado y capital pendiente.

**CA-02. Consulta de cuotas**

- Dado un préstamo activo.

- Cuando se solicita su plan.

- Entonces se devuelven las cuotas ordenadas por número.

**CA-03. Información económica**

- Dada una cuota.

- Cuando se consulta.

- Entonces se muestran principal, intereses, total, importes pagados y pendiente.

**CA-04. Consulta de saldo**

- Dado un préstamo activo.

- Cuando se consulta su saldo.

- Entonces se devuelve el principal pendiente y los importes adicionales pendientes disponibles en el modelo.

**CA-05. Préstamo inexistente**

- Dado un identificador inexistente.

- Cuando se consulta.

- Entonces se devuelve HTTP 404.

**CA-06. Plan no generado**

- Dada una solicitud todavía no activada.

- Cuando se consultan sus cuotas contractuales.

- Entonces se devuelve una lista vacía y no se genera automáticamente un plan.

# 10. Historias de usuario del MVP 2

## HU-09. Autenticación y autorización

**Prioridad:** P1

**Casos de uso:** CU-14 y CU-15

**Requisito:** RF-10

### Historia de usuario

Como **usuario de LoanManager**, quiero identificarme mediante mis credenciales, para acceder únicamente a las funcionalidades autorizadas.

### Endpoints principales

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<tbody>
<tr class="odd">
<td><p>1 POST /api/v1/auth/login</p>
<p>2 POST /api/v1/auth/logout</p>
<p>3 GET /api/v1/usuarios/me</p></td>
</tr>
</tbody>
</table>

### Criterios de aceptación

1.  **Dado** un usuario activo con credenciales correctas, **cuando** inicia sesión, **entonces** obtiene una sesión o token válido.

2.  **Dado** un usuario con contraseña incorrecta, **cuando** intenta acceder, **entonces** recibe HTTP 401.

3.  **Dado** un usuario CONSULTA, **cuando** intenta registrar un pago, **entonces** recibe HTTP 403.

4.  **Dado** un usuario desactivado, **cuando** intenta autenticarse, **entonces** se rechaza el acceso.

5.  **Dado** un token expirado o revocado, **cuando** se utiliza, **entonces** no permite acceder a recursos protegidos.

## HU-10. Registrar pagos completos y parciales

**Prioridad:** P1

**Casos de uso:** CU-16 y CU-17

**Requisito:** RF-06

**Endpoint:** POST /api/v1/prestamos/{id}/pagos

### Historia de usuario

Como **gestor bancario**, quiero registrar los pagos recibidos y distribuirlos entre las obligaciones pendientes, para mantener actualizados los saldos del préstamo.

### Petición

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<tbody>
<tr class="odd">
<td><p>1 POST /api/v1/prestamos/{id}/pagos</p>
<p>2 Idempotency-Key: 5bbb84bd-758e-4e50-a216-fdc52aa242af</p>
<p>3 Content-Type: application/json</p></td>
</tr>
</tbody>
</table>

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<tbody>
<tr class="odd">
<td><p>1 {</p>
<p>2   "importe": 100.00,</p>
<p>3   "fechaPago": "2027-03-01",</p>
<p>4   "referenciaExterna": "PAGO-001",</p>
<p>5   "concepto": "Pago parcial de cuota"</p>
<p>6 }</p></td>
</tr>
</tbody>
</table>

### Ejemplo funcional

Supongamos una cuota de:

- Principal: 250 €.

- Intereses: 50 €.

- Total: 300 €.

El cliente paga 100 €.

El sistema aplica:

- 50 € a intereses.

- 50 € a principal.

La cuota mantiene 200 € pendientes.

### Criterios de aceptación

**CA-01. Pago completo**

- Dada una cuota con 300 € pendientes.

- Cuando se registra un pago de 300 €.

- Entonces la cuota queda PAGADA.

**CA-02. Pago parcial**

- Dada una cuota de 300 €.

- Cuando se registra un pago de 100 €.

- Entonces queda PARCIALMENTE_PAGADA con 200 € pendientes.

**CA-03. Imputación**

- Dada una cuota con intereses y principal pendientes.

- Cuando se registra un pago.

- Entonces se satisfacen primero los intereses ordinarios y después el principal.

**CA-04. Capital pendiente**

- Dado un pago que amortiza 50 € de principal.

- Cuando se registra correctamente.

- Entonces el capital pendiente disminuye en 50 €.

**CA-05. Importe inválido**

- Dado un pago de importe cero o negativo.

- Cuando se intenta registrar.

- Entonces se devuelve HTTP 400.

**CA-06. Pago duplicado**

- Dada una operación ya procesada.

- Cuando se repite con la misma clave de idempotencia y el mismo contenido.

- Entonces se devuelve el resultado original sin crear otro pago.

**CA-07. Clave reutilizada incorrectamente**

- Dada una clave utilizada anteriormente.

- Cuando se reutiliza con otro importe.

- Entonces se devuelve HTTP 409.

**CA-08. Integridad transaccional**

- Dado un error al actualizar el capital pendiente.

- Cuando se procesa el pago.

- Entonces se revierte el registro completo.

**CA-09. Concurrencia**

- Dadas dos solicitudes simultáneas sobre la misma deuda.

- Cuando ambas intentan liquidarla.

- Entonces el sistema impide que se pague más de lo pendiente.

## HU-11. Consultar histórico de pagos

**Prioridad:** P1

**Caso de uso:** CU-18

**Requisito:** RF-06.05

### Historia de usuario

Como **gestor bancario**, quiero consultar los pagos realizados sobre un préstamo, para conocer cómo se han satisfecho sus obligaciones.

### Endpoint

GET /api/v1/prestamos/{id}/pagos

### Criterios de aceptación

1.  Se muestran los pagos ordenados por fecha.

2.  Cada pago incluye su importe y referencia.

3.  Se puede consultar su distribución entre principal e intereses.

4.  Los pagos revertidos permanecen visibles e identificados.

5.  Un préstamo sin pagos devuelve una colección vacía.

## HU-12. Detectar y consultar impagos

**Prioridad:** P1

**Casos de uso:** CU-19 y CU-20

**Requisito:** RF-08

### Historia de usuario

Como **gestor bancario**, quiero identificar préstamos con cuotas vencidas y cantidades pendientes, para realizar su seguimiento y regularización.

### Endpoints

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<tbody>
<tr class="odd">
<td><p>1 GET /api/v1/prestamos/{id}/impagos</p>
<p>2 GET /api/v1/cuotas?vencida=true</p></td>
</tr>
</tbody>
</table>

La detección automática se ejecutará mediante un proceso interno programado, no mediante un endpoint público.

### Criterios de aceptación

**CA-01. Detección de vencimiento**

- Dada una cuota con fecha de vencimiento anterior a la fecha de negocio e importe pendiente positivo.

- Cuando se evalúa.

- Entonces se identifica como vencida.

**CA-02. Cálculo de atraso**

- Dada una cuota vencida el 01/03/2027.

- Cuando se evalúa a fecha 10/03/2027.

- Entonces presenta 9 días naturales de atraso.

**CA-03. Importe vencido**

- Dadas varias cuotas vencidas.

- Cuando se consulta el préstamo.

- Entonces se muestra la suma de sus importes pendientes.

**CA-04. Cuota pagada**

- Dada una cuota completamente liquidada.

- Cuando se ejecuta la detección.

- Entonces no se considera impagada actualmente.

**CA-05. Idempotencia del proceso**

- Dado un préstamo con impagos detectados.

- Cuando se ejecuta dos veces el proceso sin cambios en los datos.

- Entonces no se duplican registros ni eventos de transición.

## HU-13. Regularizar impagos

**Prioridad:** P1

**Caso de uso:** CU-21

**Requisito:** RF-08.03

### Historia de usuario

Como **gestor bancario**, quiero registrar pagos que permitan regularizar cuotas vencidas, para actualizar correctamente la situación de morosidad.

### Endpoint

POST /api/v1/prestamos/{id}/pagos

### Criterios de aceptación

1.  Dadas varias cuotas vencidas, el pago se aplica según el orden de imputación configurado.

2.  Las cuotas completamente satisfechas dejan de presentar deuda vencida.

3.  Si permanece algún importe vencido pendiente, el préstamo continúa en situación CON_IMPAGOS.

4.  Cuando desaparecen todos los importes vencidos, la situación actual pasa a AL_DIA.

5.  El histórico de los retrasos anteriores permanece disponible.

## HU-14. Finalizar préstamo amortizado

**Prioridad:** P1

**Caso de uso:** CU-22

**Requisito:** RF-09

### Historia de usuario

Como **sistema**, quiero identificar cuándo un préstamo ha sido completamente devuelto, para actualizar automáticamente su estado contractual.

### Criterios de aceptación

1.  El capital pendiente debe ser cero.

2.  No deben existir intereses u otros importes exigibles pendientes.

3.  No deben existir cuotas pendientes de liquidación.

4.  El préstamo pasa a AMORTIZADO cuando se cumplen las condiciones.

5.  No se permiten nuevos pagos ordinarios sobre un préstamo completamente liquidado.

6.  Se conserva el histórico de operaciones.

## HU-15. Consultar auditoría y movimientos

**Prioridad:** P1

**Casos de uso:** CU-23 y CU-24

**Requisitos:** RF-11 y RF-15

### Historia de usuario

Como **gestor autorizado**, quiero consultar los movimientos y eventos de un préstamo, para reconstruir su evolución contractual y económica.

### Endpoints

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<tbody>
<tr class="odd">
<td><p>1 GET /api/v1/prestamos/{id}/movimientos</p>
<p>2 GET /api/v1/prestamos/{id}/auditoria</p></td>
</tr>
</tbody>
</table>

### Criterios de aceptación

1.  Se registran los movimientos económicos relevantes.

2.  Cada movimiento conserva su fecha, importe, tipo y referencia.

3.  Los cambios contractuales relevantes generan eventos de auditoría.

4.  Los registros identifican al usuario o proceso responsable.

5.  No se permite eliminar movimientos mediante operaciones ordinarias.

6.  Los usuarios sin permisos reciben HTTP 403.

# 11. Historias de usuario del MVP 3

Estas funcionalidades amplían el dominio sin bloquear la primera entrega.

| Historia  | Descripción                     | Criterios de aceptación principales                                                        |
|-----------|---------------------------------|--------------------------------------------------------------------------------------------|
| **HU-16** | Amortización anticipada parcial | Reduce principal, recalcula cuotas futuras y conserva versiones anteriores del plan        |
| **HU-17** | Cancelación anticipada total    | Calcula liquidación, registra pago y finaliza el préstamo únicamente cuando no queda deuda |
| **HU-18** | Reversión de pagos              | Conserva pago original, registra reversión y restaura saldos sin duplicidades              |
| **HU-19** | Dashboard                       | Presenta indicadores coherentes con la cartera y permite filtrar por fecha                 |
| **HU-20** | Exposición crediticia           | Agrega principal pendiente por cliente sin duplicar importes vencidos ya incluidos         |
| **HU-21** | Posición histórica              | Reconstruye la posición económica según movimientos y reglas temporales aplicables         |

Estas historias corresponden a los requisitos avanzados de la especificación funcional y a la futura integración con Risk Exposure Hub.

# 12. Contrato REST común

Antes de implementar los endpoints, recomiendo fijar unas reglas compartidas.

## 12.1. Códigos HTTP

| Código | Utilización                         |
|--------|-------------------------------------|
| 200    | Consulta u operación correcta       |
| 201    | Recurso creado                      |
| 204    | Operación correcta sin contenido    |
| 400    | Datos de entrada inválidos          |
| 401    | Usuario no autenticado              |
| 403    | Usuario sin permisos                |
| 404    | Recurso inexistente                 |
| 409    | Conflicto de negocio o concurrencia |
| 500    | Error interno no controlado         |

## 12.2. Formato uniforme de errores

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<tbody>
<tr class="odd">
<td><p>1 {</p>
<p>2   "timestamp": "2026-12-02T16:00:00Z",</p>
<p>3   "status": 409,</p>
<p>4   "codigo": "DOCUMENTO_CLIENTE_YA_EXISTE",</p>
<p>5   "mensaje": "Ya existe un cliente con el documento indicado",</p>
<p>6   "ruta": "/api/v1/clientes",</p>
<p>7   "correlationId": "174dc72d-5158-4536-b958-9db8521c5816",</p>
<p>8   "erroresCampos": []</p>
<p>9 }</p></td>
</tr>
</tbody>
</table>

## 12.3. Validaciones generales

Todos los endpoints deberán:

- Validar los DTO de entrada.

- Comprobar las reglas de negocio.

- Controlar recursos inexistentes.

- Aplicar autorización cuando corresponda.

- Utilizar transacciones para modificaciones relacionadas.

- Evitar exponer entidades JPA directamente.

- Registrar errores con identificadores de correlación.

- Documentarse mediante OpenAPI.

Para pagos, activaciones y operaciones económicas irreversibles o sensibles, recomiendo incorporar claves de idempotencia y controles de concurrencia.

# 13. Relación entre historias de usuario y componentes Java

En tu arquitectura modular, cada historia se traducirá en componentes concretos.

Por ejemplo:

### HU-01. Crear cliente

| Capa            | Componente                  |
|-----------------|-----------------------------|
| API             | ControladorCliente          |
| DTO entrada     | PeticionCrearCliente        |
| DTO salida      | RespuestaCliente            |
| Aplicación      | CrearClienteCasoUso         |
| Dominio         | Cliente                     |
| Dominio         | EstadoCliente               |
| Persistencia    | RepositorioCliente          |
| Infraestructura | AdaptadorRepositorioCliente |
| JPA             | EntidadClienteJpa           |
| Base de datos   | clientes                    |

### HU-04. Simular préstamo

| Capa         | Componente                     |
|--------------|--------------------------------|
| API          | ControladorSimulacionPrestamo  |
| Aplicación   | SimularPrestamoCasoUso         |
| Dominio      | CalculadorAmortizacionFrancesa |
| Dominio      | PlanAmortizacion               |
| Dominio      | Cuota                          |
| Dominio      | Dinero                         |
| Persistencia | No necesaria para simular      |

### HU-10. Registrar pago

| Capa            | Componente               |
|-----------------|--------------------------|
| API             | ControladorPago          |
| Aplicación      | RegistrarPagoCasoUso     |
| Dominio         | Pago                     |
| Dominio         | AsignacionPago           |
| Dominio         | Prestamo                 |
| Dominio         | Cuota                    |
| Persistencia    | RepositorioPago          |
| Infraestructura | AdaptadorRepositorioPago |
| Base de datos   | pagos, asignaciones_pago |

Esto mantiene la separación entre API, aplicación, dominio e infraestructura establecida en Arquitectura Inicial.

# 14. Definition of Done: cuándo considerar terminada una historia

Una historia de usuario no estará terminada únicamente porque el endpoint devuelva HTTP 200.

Deberá cumplir:

- Caso de uso implementado.

- Endpoint REST disponible.

- DTO de entrada y salida definidos.

- Validaciones implementadas.

- Reglas de negocio verificadas.

- Persistencia correcta, cuando corresponda.

- Gestión de errores homogénea.

- Pruebas unitarias correctas.

- Pruebas de integración correctas.

- Documentación OpenAPI actualizada.

- Código versionado en Git.

- Criterios de aceptación superados.

Para historias económicas, añade:

- Cuadre de importes.

- Control de concurrencia.

- Idempotencia cuando proceda.

- Integridad transaccional.

- Auditoría de operaciones relevantes.

# 15. Backlog recomendado para empezar a programar

Aunque hemos definido el alcance completo, yo organizaría tu trabajo inmediato de esta manera:

| Orden | Historia | Entregable                      |
|-------|----------|---------------------------------|
| 1     | HU-01    | Crear cliente                   |
| 2     | HU-02    | Consultar y buscar clientes     |
| 3     | HU-03    | Modificar y desactivar clientes |
| 4     | HU-04    | Simular préstamo francés        |
| 5     | HU-05    | Crear solicitud                 |
| 6     | HU-06    | Aprobar o rechazar              |
| 7     | HU-07    | Formalizar y activar            |
| 8     | HU-08    | Consultar préstamo y cuotas     |
| 9     | HU-09    | Autenticación y permisos        |
| 10    | HU-10    | Registrar pagos                 |
| 11    | HU-11    | Consultar pagos                 |
| 12    | HU-12    | Detectar impagos                |
| 13    | HU-13    | Regularizar impagos             |
| 14    | HU-14    | Finalizar préstamos             |
| 15    | HU-15    | Auditoría y movimientos         |

## Primer incremento de desarrollo

Tu primera entrega real debería contener únicamente:

**HU-01 + HU-02 + HU-03**

Con ellas podrás demostrar:

- Gestión de entidades.

- Validaciones.

- Persistencia.

- Consultas y filtros.

- Gestión de errores.

- Pruebas unitarias y de integración.

Después implementarás **HU-04**, que será el primer módulo con lógica financiera.

### Una decisión importante antes de continuar

Te recomiendo mantener **una sola entidad** Prestamo **desde BORRADOR hasta su finalización** durante el MVP, en lugar de crear inmediatamente entidades independientes para solicitudes y préstamos.

Así reduces la complejidad inicial sin perder el control de estados. Más adelante podrás separar SolicitudPrestamo y Prestamo si las necesidades del dominio lo justifican.

También conservaría separados el estado contractual y la situación de pago, para que un préstamo pueda estar ACTIVO y CON_IMPAGOS simultáneamente.

## Resultado

Con esta especificación ya tienes:

- Un catálogo de casos de uso.

- Los endpoints REST prioritarios.

- Historias de usuario vinculadas a requisitos funcionales.

- Criterios de aceptación verificables.

- Ejemplos de peticiones y respuestas.

- Una propuesta de componentes Java.

- Un backlog ordenado por dependencias.

**El siguiente paso natural es implementar HU-01: Crear cliente**, comenzando por Cliente, EstadoCliente, CrearClienteCasoUso, RepositorioCliente y ControladorCliente.

He convertido los requisitos de negocio en entregables comprobables, manteniendo la trazabilidad entre requisito, caso de uso, historia, endpoint y prueba. Esto te permitirá avanzar de forma incremental y saber exactamente qué debe cumplir cada funcionalidad antes de darla por terminada.
