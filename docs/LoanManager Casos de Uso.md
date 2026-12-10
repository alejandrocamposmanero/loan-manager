# LoanManager: Especificación de requisitos funcionales y conceptos de negocio

Alejandro, tomando como referencia los documentos Requisitos Aplicación, Arquitectura Inicial y Punto de partida app, vamos a definir los requisitos funcionales de **LoanManager** con suficiente detalle para que puedas utilizarlos como documentación de negocio durante el desarrollo.

La idea es que no te limites a programar una API que almacene préstamos, sino que entiendas **cómo funciona realmente la gestión de un préstamo bancario, qué reglas debe cumplir la aplicación y cómo se relacionan sus diferentes operaciones**.

Separaré los requisitos que ya habíamos definido de algunas reglas adicionales que te recomiendo incorporar para evitar inconsistencias.

# 1. Descripción general de LoanManager

## 1.1. Objetivo de la aplicación

LoanManager será una aplicación de gestión de préstamos que permitirá administrar el ciclo de vida completo de una operación crediticia.

Esto incluye:

1.  Registrar clientes.

2.  Simular préstamos.

3.  Crear solicitudes de financiación.

4.  Aprobar o rechazar solicitudes.

5.  Formalizar y activar préstamos.

6.  Generar planes de amortización.

7.  Consultar cuotas y vencimientos.

8.  Registrar pagos.

9.  Gestionar amortizaciones anticipadas.

10. Detectar impagos.

11. Regularizar deudas pendientes.

12. Cancelar préstamos.

13. Consultar información financiera.

14. Gestionar usuarios y permisos.

15. Mantener un histórico de operaciones.

Este alcance está alineado con la arquitectura funcional que hemos diseñado.

## 1.2. Ejemplo del funcionamiento completo

Imagina que un cliente solicita un préstamo personal.

**Datos de la operación:**

| Concepto                | Valor              |
|-------------------------|--------------------|
| Cliente                 | Juan García        |
| Capital solicitado      | 12.000 €           |
| Tipo de interés anual   | 6 %                |
| Plazo                   | 24 meses           |
| Sistema de amortización | Francés            |
| Periodicidad            | Mensual            |
| Finalidad               | Compra de vehículo |

El funcionamiento sería:

**Primero: solicitud**

Juan solicita 12.000 €.

**Segundo: simulación**

LoanManager calcula cuánto pagaría mensualmente y genera un calendario estimado de pagos.

**Tercero: aprobación**

Un gestor revisa la solicitud y decide aprobarla o rechazarla.

**Cuarto: formalización**

Se registran las condiciones definitivas del préstamo.

**Quinto: activación**

Se registra la entrega del dinero y el préstamo comienza a estar vigente.

**Sexto: devolución**

Juan comienza a pagar sus cuotas mensuales.

**Séptimo: seguimiento**

La aplicación controla:

- Cuánto dinero ha devuelto.

- Cuántos intereses ha pagado.

- Cuánto capital debe todavía.

- Qué cuotas están pendientes.

- Si existen impagos.

**Octavo: finalización**

Cuando se devuelve toda la deuda exigible, el préstamo se considera liquidado.

Este será el proceso de negocio que vamos a implementar.

# 2. Conceptos fundamentales del negocio bancario

Antes de definir los requisitos, necesitas conocer algunos conceptos que aparecerán constantemente en el código.

## 2.1. Préstamo

Un préstamo es una operación financiera mediante la cual una entidad entrega una cantidad de dinero a un cliente, que se compromete a devolverla bajo unas condiciones pactadas.

Normalmente implica:

- Capital prestado.

- Tipo de interés.

- Plazo de devolución.

- Calendario de pagos.

- Posibles comisiones.

**Ejemplo:**

El banco entrega 10.000 € a un cliente.

El cliente deberá devolver esos 10.000 € y los intereses correspondientes.

Es importante entender que **el capital prestado y los intereses son conceptos diferentes**.

## 2.2. Principal o capital

El principal es el dinero que el banco presta al cliente.

Ejemplo:

Un cliente solicita 20.000 €.

Su capital inicial es:

**20.000 €**

Cuando empieza a devolver el préstamo, parte de cada cuota reduce ese capital.

Si ha devuelto 3.000 € de principal, su capital pendiente será:

**17.000 €**

Los intereses que haya pagado no reducen directamente el principal.

## 2.3. Capital pendiente

Es la parte del principal que todavía no se ha devuelto.

Debes distinguir:

| Concepto             | Significado                                                                    |
|----------------------|--------------------------------------------------------------------------------|
| Capital inicial      | Dinero originalmente prestado                                                  |
| Capital amortizado   | Principal que ya se ha devuelto                                                |
| Capital pendiente    | Principal que todavía se debe                                                  |
| Intereses pendientes | Intereses devengados y todavía no pagados                                      |
| Deuda total          | Conjunto de importes exigibles y pendientes según las condiciones del contrato |

Por ejemplo:

- Capital inicial: 10.000 €.

- Principal devuelto: 2.000 €.

- Capital pendiente: 8.000 €.

- Intereses pendientes: 40 €.

El capital pendiente es 8.000 €, pero la deuda que debe atender el cliente incluye también los intereses pendientes.

**Regla importante:** no debes utilizar indistintamente capital pendiente y deuda total.

## 2.4. Tipo de interés

Es el porcentaje que se aplica para calcular el coste financiero del préstamo.

Hay dos conceptos especialmente importantes.

### TIN: Tipo de Interés Nominal

Es el tipo utilizado como referencia contractual para calcular intereses.

Por ejemplo:

Un préstamo tiene un TIN anual del 6 %.

Si las cuotas son mensuales y utilizamos una convención nominal con división entre doce:

<img src="media/p7yqzclje9boky6jowuru.png" style="width:6.27083in;height:1.58333in" />

El tipo periódico será del 0,5 % mensual.

Esta es la convención que utilizaremos inicialmente en LoanManager.

### TAE: Tasa Anual Equivalente

La TAE expresa el coste o rendimiento anual equivalente considerando la periodicidad y, cuando corresponde, determinados gastos y comisiones.

No es lo mismo que el TIN.

Por ejemplo, con un TIN del 6 %, capitalización mensual y sin otros gastos, la tasa anual efectiva será superior al 6 %.

**Recomendación:** para la primera versión utiliza TIN fijo y deja el cálculo de TAE contractual para una fase posterior, porque requiere definir correctamente flujos de caja, fechas, gastos y convenciones aplicables.

## 2.5. Amortización

Amortizar significa devolver capital del préstamo.

Ejemplo:

Una cuota mensual es de 300 €:

- 50 € corresponden a intereses.

- 250 € corresponden a devolución de principal.

La amortización de capital es de 250 €.

El capital pendiente disminuye en 250 €, no en 300 €.

## 2.6. Cuota

Es el importe que debe pagar el cliente en una fecha determinada.

Una cuota puede contener:

- Amortización de principal.

- Intereses ordinarios.

- Comisiones, si están previstas.

Los intereses de demora pueden surgir posteriormente si existe retraso, según las condiciones y reglas aplicables.

Ejemplo:

| Componente      | Importe   |
|-----------------|-----------|
| Principal       | 250 €     |
| Intereses       | 45 €      |
| Comisión        | 5 €       |
| **Cuota total** | **300 €** |

En la primera versión trabajaremos principalmente con principal e intereses.

## 2.7. Vencimiento

Es la fecha en la que una obligación de pago debe satisfacerse.

Por ejemplo:

- Primera cuota: 01/01/2027.

- Segunda cuota: 01/02/2027.

- Tercera cuota: 01/03/2027.

Si el cliente no paga una cuota cuando corresponde, puede pasar a situación de vencida.

Debes distinguir:

- **Vencimiento de cuota:** fecha de pago de una cuota concreta.

- **Vencimiento final del préstamo:** fecha prevista para devolver el préstamo completamente.

## 2.8. Devengo de intereses

El devengo es el reconocimiento de los intereses generados por el transcurso del tiempo, aunque todavía no se hayan cobrado.

Ejemplo:

Un préstamo genera 40 € de intereses durante un periodo.

Aunque el cliente todavía no haya pagado esos 40 €, los intereses pueden estar devengados.

Esto es especialmente importante porque:

**Devengar intereses no significa cobrarlos.**

En el MVP puedes calcular los intereses asociados a cada periodo de amortización sin implementar todavía una contabilidad diaria de devengos.

## 2.9. Impago y mora

Un impago se produce cuando una obligación no se satisface en las condiciones previstas.

Ejemplo:

Una cuota de 300 € vence el 1 de marzo.

El 5 de marzo todavía no se ha pagado.

La aplicación debe identificar que existe un importe vencido pendiente.

La mora describe la situación de retraso en el cumplimiento de una obligación.

Para LoanManager distinguiremos:

- Cuota pendiente no vencida.

- Cuota vencida impagada.

- Cuota parcialmente pagada.

- Cuota totalmente pagada.

**Importante:** una cuota vencida no implica automáticamente que el préstamo esté en default regulatorio. Ese concepto requiere reglas adicionales que no implementaremos en el MVP.

# 3. RF-01. Gestión de clientes

**Prioridad: Alta**

## 3.1. Objetivo funcional

La aplicación deberá permitir registrar, consultar, modificar y desactivar clientes.

Un cliente será la persona titular de uno o varios préstamos.

Este módulo está expresamente contemplado en la arquitectura inicial.

## 3.2. RF-01.01. Alta de clientes

La aplicación permitirá crear un nuevo cliente.

### Información necesaria

| Campo               | Descripción               | Obligatorio |
|---------------------|---------------------------|-------------|
| Identificador       | UUID interno              | Automático  |
| Nombre              | Nombre del cliente        | Sí          |
| Apellidos           | Apellidos                 | Sí          |
| Tipo de documento   | DNI, NIE, pasaporte, etc. | Sí          |
| Número de documento | Identificador documental  | Sí          |
| Email               | Correo electrónico        | No          |
| Teléfono            | Teléfono de contacto      | No          |
| Estado              | ACTIVO o INACTIVO         | Automático  |
| Fecha de creación   | Fecha del alta            | Automático  |

### Reglas de negocio

**RN-01:** No podrán existir dos clientes con la misma combinación normalizada de tipo y número de documento dentro del ámbito de identificación definido.

**RN-02:** El cliente se creará inicialmente en estado ACTIVO.

**RN-03:** Los campos obligatorios deberán estar informados.

**RN-04:** El sistema generará automáticamente un identificador único.

**RN-05:** El sistema deberá validar el formato del documento según su tipo, sin confundir validación de formato con verificación real de identidad.

### Ejemplo

Un gestor intenta registrar:

- Nombre: Juan.

- Apellidos: García.

- DNI: 12345678Z.

Si el documento ya existe, la aplicación deberá rechazar el alta.

Respuesta funcional:

> Ya existe un cliente registrado con el documento indicado.

No deberá crear un segundo cliente.

## 3.3. RF-01.02. Consulta de clientes

La aplicación permitirá consultar los datos de un cliente mediante:

- Identificador interno.

- Documento.

- Nombre y apellidos.

También deberá permitir listar clientes con paginación.

### Ejemplo

Un gestor introduce:

12345678Z

El sistema devuelve:

- Datos identificativos.

- Estado.

- Fecha de alta.

- Préstamos asociados.

## 3.4. RF-01.03. Modificación de clientes

La aplicación permitirá modificar determinados datos del cliente.

Por ejemplo:

- Email.

- Teléfono.

- Nombre.

- Apellidos.

Los cambios de documento deberán someterse a validaciones adicionales, porque pueden afectar a la identificación del titular.

**Regla de negocio:** modificar los datos personales de un cliente no debe alterar sus préstamos ni sus movimientos económicos.

## 3.5. RF-01.04. Desactivación de clientes

La aplicación permitirá cambiar el estado de un cliente de ACTIVO a INACTIVO.

No se eliminará físicamente cuando tenga operaciones asociadas.

### Ejemplo

Juan tiene un préstamo activo.

Un gestor intenta desactivar su ficha.

**Política propuesta:** el sistema rechazará la desactivación mientras tenga préstamos activos o deudas pendientes. Una vez liquidadas sus operaciones, podrá desactivarse.

Esta regla es una decisión funcional recomendada, no una exigencia bancaria universal.

## 3.6. Criterios de aceptación

El requisito estará completado cuando:

- Se puedan crear clientes válidos.

- Se impidan documentos duplicados.

- Se puedan consultar clientes.

- Se puedan modificar sus datos.

- Se puedan desactivar según las reglas establecidas.

- No se eliminen accidentalmente clientes con operaciones.

- Se registren los cambios relevantes.

# 4. RF-02. Simulación de préstamos

**Prioridad: Alta**

Este será uno de los módulos más interesantes de LoanManager, porque introduce cálculos financieros reales.

## 4.1. Objetivo funcional

La aplicación permitirá simular un préstamo antes de solicitarlo o formalizarlo.

Una simulación no representa todavía una deuda real.

Su finalidad es mostrar al usuario las condiciones económicas estimadas de una financiación.

## 4.2. RF-02.01. Introducción de condiciones

El usuario introducirá:

| Campo                        | Ejemplo    |
|------------------------------|------------|
| Capital solicitado           | 10.000 €   |
| Tipo de interés anual        | 6 %        |
| Plazo                        | 12 meses   |
| Periodicidad                 | Mensual    |
| Sistema de amortización      | Francés    |
| Fecha del primer vencimiento | 01/01/2027 |

La aplicación calculará:

- Cuota periódica.

- Intereses totales previstos.

- Importe total a devolver.

- Plan de amortización.

- Capital pendiente después de cada cuota.

## 4.3. Concepto de negocio: sistema de amortización francés

El sistema francés es uno de los sistemas habituales de amortización de préstamos.

Su característica principal es que, **con tipo fijo, periodicidad regular y sin cambios contractuales, la cuota de principal más intereses permanece constante**, salvo ajustes de redondeo.

Sin embargo, su composición cambia.

Al principio:

- Se pagan más intereses.

- Se amortiza menos capital.

Al final:

- Se pagan menos intereses.

- Se amortiza más capital.

### ¿Por qué ocurre?

Porque los intereses se calculan sobre el capital pendiente.

Al comienzo, el cliente debe mucho dinero y genera más intereses.

Conforme devuelve principal, los intereses disminuyen.

### Fórmula de la cuota francesa

<img src="media/q-iyci5y7rfho-fdqmbmz.png" style="width:6.27083in;height:1.73958in" />

Donde:

- **C:** cuota periódica.

- **P:** capital inicial.

- **i:** tipo de interés periódico.

- **n:** número de cuotas.

Para un TIN anual con pagos mensuales:

<img src="media/jmtfginmd_hd8wkrjfgau.png" style="width:6.27083in;height:1.60417in" />

El TIN debe introducirse como valor decimal en la fórmula.

Por ejemplo, 6 % se representa como 0,06.

Cuando el tipo periódico es cero, la cuota se obtiene dividiendo el capital entre el número de periodos.

### Ejemplo práctico

Supongamos:

- Capital: 1.200 €.

- Interés anual: 12 %.

- Plazo: 12 meses.

- Tipo mensual: 1 %.

La cuota mensual será aproximadamente:

**106,62 €**

Observa cómo evoluciona el préstamo.

**Primera cuota:**

- Capital pendiente inicial: 1.200 €.

- Intereses: 12 €.

- Cuota: 106,62 €.

- Principal amortizado: 94,62 €.

- Capital pendiente posterior: 1.105,38 €.

**Segunda cuota:**

- Capital pendiente inicial: 1.105,38 €.

- Intereses: aproximadamente 11,05 €.

- Cuota: 106,62 €.

- Principal amortizado: aproximadamente 95,57 €.

- Capital pendiente posterior: aproximadamente 1.009,81 €.

La cuota se mantiene aproximadamente constante, pero cada mes aumenta la parte destinada a devolver capital.

Los importes son ilustrativos y están redondeados. El cálculo definitivo debe aplicar una política de precisión consistente.

## 4.4. RF-02.02. Generación del plan de amortización

El sistema deberá generar una cuota por cada periodo.

Cada registro contendrá:

- Número de cuota.

- Fecha de vencimiento.

- Capital pendiente inicial del periodo.

- Intereses correspondientes.

- Principal amortizado.

- Importe total.

- Capital pendiente final.

### Reglas de negocio

**RN-06:** El capital solicitado deberá ser positivo.

**RN-07:** El plazo deberá ser mayor que cero.

**RN-08:** El tipo de interés deberá estar dentro de los límites admitidos por el producto.

**RN-09:** La suma del principal amortizado deberá coincidir con el capital inicial.

**RN-10:** El capital pendiente final deberá ser cero.

**RN-11:** Se ajustará la última cuota cuando sea necesario para corregir diferencias de redondeo.

**RN-12:** Los cálculos monetarios utilizarán BigDecimal, con dos decimales para importes y una precisión interna superior.

En tu arquitectura ya habíamos establecido RoundingMode.HALF_EVEN como política inicial.

## 4.5. RF-02.03. Consulta de resultados

El simulador deberá mostrar:

- Cuota mensual.

- Capital solicitado.

- Intereses previstos.

- Coste total estimado.

- Calendario completo de cuotas.

También permitirá realizar nuevas simulaciones modificando las condiciones.

**Regla importante:** simular un préstamo no debe generar automáticamente una operación activa ni modificar el saldo de ningún cliente.

# 5. RF-03. Gestión de solicitudes de préstamo

**Prioridad: Alta**

## 5.1. Objetivo funcional

La aplicación permitirá registrar solicitudes de financiación asociadas a clientes existentes.

Una solicitud representa la intención de contratar un préstamo, pero todavía no implica que el dinero haya sido entregado.

## 5.2. RF-03.01. Creación de solicitudes

Para registrar una solicitud se deberán informar:

- Cliente.

- Capital solicitado.

- Tipo de interés propuesto.

- Plazo.

- Sistema de amortización.

- Periodicidad.

- Fecha prevista de formalización.

- Fecha del primer vencimiento.

- Finalidad del préstamo.

### Reglas de negocio

**RN-13:** El cliente deberá existir y estar activo.

**RN-14:** El capital solicitado deberá cumplir los límites configurados.

**RN-15:** El préstamo comenzará en estado BORRADOR.

**RN-16:** No se generará deuda exigible por crear una solicitud.

**RN-17:** No se permitirá activar un préstamo que no haya sido aprobado.

### Ejemplo

Juan solicita 15.000 €.

El gestor registra la operación.

El sistema genera:

- Número: PRESTAMO-000001.

- Cliente: Juan García.

- Capital solicitado: 15.000 €.

- Estado: BORRADOR.

En este momento Juan todavía no debe 15.000 € por esa solicitud.

## 5.3. RF-03.02. Envío a aprobación

El usuario podrá enviar una solicitud a revisión.

El préstamo pasará de:

BORRADOR → PENDIENTE_APROBACION

A partir de ese momento, las condiciones económicas quedarán bloqueadas para su modificación ordinaria.

Si se necesitan cambios, deberá devolverse a borrador mediante una transición controlada o generarse una nueva versión de la solicitud.

## 5.4. RF-03.03. Aprobación o rechazo

Un usuario autorizado podrá:

- Aprobar.

- Rechazar.

- Registrar una observación.

- Consultar quién tomó la decisión y cuándo.

### Ejemplo

Solicitud:

- Capital: 15.000 €.

- Plazo: 36 meses.

- TIN: 5 %.

El gestor aprueba la solicitud.

Nuevo estado:

APROBADO

**Importante:** para este proyecto, la aprobación será una decisión manual. No implica implementar un modelo real de scoring, solvencia o concesión responsable de crédito.

Como mejora de control, recomiendo que quien aprueba no sea necesariamente quien creó la solicitud, aunque esa separación puede dejarse para una versión posterior.

# 6. RF-04. Formalización y activación de préstamos

**Prioridad: Alta**

## 6.1. Objetivo funcional

La aplicación permitirá convertir una solicitud aprobada en un préstamo formalizado y posteriormente activarlo.

## 6.2. Concepto de negocio: formalización

La formalización es el proceso por el que se establecen definitivamente las condiciones contractuales.

Entre ellas:

- Capital concedido.

- Tipo de interés.

- Plazo.

- Fechas.

- Comisiones.

- Condiciones de devolución.

Una solicitud aprobada todavía puede estar pendiente de formalización.

Por tanto, **aprobación, formalización y desembolso no son necesariamente el mismo acontecimiento**.

## 6.3. Concepto de negocio: desembolso

El desembolso es la entrega efectiva del dinero al cliente.

Ejemplo:

El banco aprueba un préstamo de 10.000 €.

Posteriormente se formaliza.

Finalmente, se entregan los 10.000 €.

En una implementación bancaria completa, el desembolso se registraría como un movimiento financiero y podría integrarse con sistemas contables o de pagos.

En LoanManager, inicialmente bastará con registrar un desembolso simulado.

## 6.4. RF-04.01. Activación

La aplicación permitirá activar un préstamo cuando:

1.  Exista una aprobación válida.

2.  Se hayan registrado las condiciones definitivas.

3.  Exista una fecha de formalización.

4.  Se haya registrado el desembolso simulado.

5.  Se haya generado correctamente el plan de amortización.

El préstamo pasará a:

ACTIVO

### Reglas de negocio

**RN-18:** No se podrá activar una solicitud rechazada.

**RN-19:** No se podrá activar dos veces el mismo préstamo.

**RN-20:** La activación deberá conservar las condiciones contractuales utilizadas para calcular el plan.

**RN-21:** La generación y persistencia del plan de amortización deberán realizarse de forma consistente.

### Ejemplo

Préstamo aprobado:

- Capital: 10.000 €.

- Plazo: 36 meses.

- TIN: 4 %.

Se formaliza y registra el desembolso.

El sistema:

- Cambia el estado a ACTIVO.

- Registra la fecha de activación.

- Genera 36 cuotas.

- Inicializa el capital pendiente en 10.000 €.

# 7. RF-05. Gestión del plan de amortización y cuotas

**Prioridad: Alta**

## 7.1. Objetivo funcional

La aplicación deberá permitir consultar y controlar todas las cuotas asociadas a un préstamo.

En el modelo inicial, cada préstamo tendrá un plan de amortización generado al activarse.

## 7.2. RF-05.01. Consulta de cuotas

El sistema permitirá consultar:

- Todas las cuotas.

- Cuotas pendientes.

- Cuotas pagadas.

- Cuotas parcialmente pagadas.

- Cuotas vencidas.

- Próximo vencimiento.

Cada cuota tendrá:

| Campo                | Descripción                        |
|----------------------|------------------------------------|
| Número               | Posición dentro del plan           |
| Fecha de vencimiento | Fecha prevista de pago             |
| Principal            | Capital que corresponde amortizar  |
| Intereses            | Intereses ordinarios               |
| Importe total        | Importe exigible según el plan     |
| Principal pagado     | Principal efectivamente amortizado |
| Intereses pagados    | Intereses efectivamente cobrados   |
| Importe pendiente    | Parte todavía no satisfecha        |
| Estado               | Situación actual                   |

## 7.3. RF-05.02. Gestión del estado de cuotas

Los estados iniciales serán:

**PENDIENTE**

La cuota todavía no está completamente pagada y no ha vencido.

**PARCIALMENTE_PAGADA**

Se ha recibido dinero, pero todavía queda importe pendiente.

**PAGADA**

Se ha satisfecho completamente la obligación correspondiente.

**VENCIDA**

Ha superado su fecha de vencimiento y mantiene deuda pendiente.

**CANCELADA**

La cuota deja de ser exigible por una operación contractual válida, como una cancelación anticipada.

### Consideración importante

Una cuota puede estar simultáneamente parcialmente pagada y vencida.

Para evitar perder información, recomiendo guardar:

- Estado de liquidación: PENDIENTE, PARCIAL, PAGADA o CANCELADA.

- Indicador de vencimiento: vencida o no vencida.

Así puedes representar correctamente una cuota que ha recibido un pago parcial, pero sigue teniendo deuda vencida.

## 7.4. RF-05.03. Actualización de cuotas

Cuando se registre un pago, la aplicación deberá actualizar:

- Principal pagado.

- Intereses pagados.

- Importe pendiente.

- Estado de liquidación.

- Fecha de liquidación completa, cuando corresponda.

No deberá modificar los importes originalmente previstos sin una operación de modificación contractual o recálculo justificada.

# 8. RF-06. Registro y gestión de pagos

**Prioridad: Alta**

Este módulo será especialmente importante porque aquí empieza la gestión económica real de los préstamos.

## 8.1. Objetivo funcional

La aplicación permitirá registrar pagos realizados por los clientes y distribuirlos entre las obligaciones pendientes.

En el diseño original distinguimos entre Pago y AsignacionPago, precisamente para separar el dinero recibido de su aplicación a principal, intereses y otros conceptos.

## 8.2. Concepto de negocio: pago frente a amortización

Aunque están relacionados, no son exactamente lo mismo.

**Pago:** dinero que entrega el cliente.

**Amortización:** parte del pago que reduce el principal.

### Ejemplo

Un cliente paga 400 €.

El sistema distribuye:

- Intereses: 50 €.

- Principal: 350 €.

El pago recibido es de 400 €.

La amortización de principal es de 350 €.

Por tanto, el capital pendiente se reduce únicamente en 350 €.

## 8.3. RF-06.01. Registro de pagos completos

El sistema permitirá registrar el pago completo de una cuota.

Datos necesarios:

- Préstamo.

- Importe.

- Fecha de pago.

- Referencia de operación.

- Concepto.

- Usuario que registra el pago.

### Ejemplo

Cuota pendiente:

300 €.

El cliente paga:

300 €.

Resultado:

- Pago registrado.

- Cuota completamente liquidada.

- Estado PAGADA.

- Capital pendiente actualizado por el principal amortizado.

## 8.4. RF-06.02. Pagos parciales

El sistema permitirá registrar pagos inferiores al importe pendiente.

### Ejemplo

Una cuota contiene:

| Concepto  | Importe |
|-----------|---------|
| Principal | 250 €   |
| Intereses | 50 €    |
| Total     | 300 €   |

El cliente paga 100 €.

Aplicando la política inicial de imputación:

1.  Se satisfacen 50 € de intereses.

2.  Los otros 50 € se aplican a principal.

Resultado:

- Intereses pagados: 50 €.

- Principal pagado: 50 €.

- Principal de la cuota pendiente: 200 €.

- Importe pendiente de cuota: 200 €.

- Estado: PARCIALMENTE_PAGADA.

El capital pendiente del préstamo disminuye en 50 €.

## 8.5. Concepto de negocio: imputación de pagos

La imputación determina a qué conceptos se destina el dinero recibido.

Una política posible es:

1.  Intereses de demora.

2.  Comisiones exigibles.

3.  Intereses ordinarios.

4.  Principal.

Sin embargo, el orden concreto depende del contrato y de las reglas legales aplicables.

**Para el MVP:** utilizaremos primero intereses ordinarios y después principal, sin comisiones ni demora.

Cuando incorpores otros conceptos, deberás hacer configurable la prioridad de imputación.

## 8.6. RF-06.03. Aplicación a varias cuotas

Un pago podrá liquidar más de una cuota.

### Ejemplo

Un cliente tiene:

- Cuota de enero pendiente: 300 €.

- Cuota de febrero pendiente: 300 €.

- Cuota de marzo pendiente: 300 €.

Realiza un pago de 600 €.

Con una política de imputación por antigüedad, el sistema:

1.  Liquida enero.

2.  Liquida febrero.

3.  Deja marzo pendiente.

Para implementarlo, recomiendo procesar primero las obligaciones vencidas más antiguas.

## 8.7. RF-06.04. Prevención de pagos duplicados

El sistema deberá impedir que una misma operación se registre dos veces.

### Ejemplo

Un usuario registra un pago de 300 €.

La aplicación procesa correctamente la operación, pero la respuesta HTTP se pierde.

El usuario vuelve a enviar la misma petición.

Sin protección, podrían registrarse 600 €.

Para evitarlo utilizaremos una clave de idempotencia.

La misma clave y el mismo contenido deberán devolver el resultado original sin duplicar el pago.

La misma clave con un contenido diferente deberá rechazarse como conflicto.

## 8.8. RF-06.05. Consulta del histórico de pagos

El sistema permitirá consultar:

- Fecha de cada pago.

- Importe.

- Referencia.

- Cuotas afectadas.

- Distribución entre principal e intereses.

- Usuario que registró la operación.

Esto permitirá reconstruir cómo ha evolucionado económicamente el préstamo.

# 9. RF-07. Amortización anticipada

**Prioridad: Media**

## 9.1. Objetivo funcional

La aplicación permitirá devolver principal antes de las fechas originalmente previstas.

## 9.2. Concepto de negocio: amortización anticipada

Se produce cuando el cliente devuelve anticipadamente una parte o la totalidad del capital pendiente.

Existen dos modalidades principales.

### Amortización anticipada parcial

El cliente devuelve una cantidad adicional, pero el préstamo continúa existiendo.

### Amortización anticipada total

El cliente devuelve todo el capital pendiente y los demás importes necesarios para liquidar la operación.

## 9.3. RF-07.01. Amortización parcial

### Ejemplo

Un préstamo tiene:

- Capital pendiente: 8.000 €.

- Cuota mensual: 300 €.

El cliente decide amortizar anticipadamente 2.000 €.

El nuevo capital pendiente será:

**6.000 €**

A partir de aquí existen dos posibilidades.

### Opción A: reducir cuota

Se mantiene el vencimiento final del préstamo.

Se recalculan las cuotas futuras sobre el nuevo capital pendiente.

El cliente pagará menos cada mes.

### Opción B: reducir plazo

Se mantiene aproximadamente la cuota periódica.

El préstamo terminará antes.

El cliente reducirá el número de cuotas futuras.

## 9.4. Reglas de negocio

**RN-22:** No se podrá amortizar más principal del que permanece pendiente.

**RN-23:** No se podrá amortizar un préstamo que ya esté completamente liquidado.

**RN-24:** La amortización deberá registrarse como movimiento independiente.

**RN-25:** El sistema deberá recalcular las cuotas futuras cuando corresponda.

**RN-26:** Deberá conservarse el plan de amortización anterior para permitir su consulta histórica.

**RN-27:** Los intereses devengados hasta la fecha efectiva deberán tratarse según la convención contractual.

### Recomendación de implementación

No sobrescribas directamente las cuotas antiguas.

Utiliza versiones del plan de amortización:

- Versión 1: plan original.

- Versión 2: plan posterior a la amortización anticipada.

De esta forma podrás reconstruir qué calendario estaba vigente en cada momento.

# 10. RF-08. Gestión de impagos

**Prioridad: Alta**

## 10.1. Objetivo funcional

La aplicación deberá detectar automáticamente cuotas vencidas con importes pendientes y permitir consultar las situaciones de impago.

## 10.2. RF-08.01. Detección de cuotas vencidas

Una cuota se considerará vencida e impagada cuando:

- Su fecha de vencimiento sea anterior a la fecha de evaluación.

- Exista un importe pendiente superior a cero.

### Ejemplo

Cuota:

- Vencimiento: 01/03/2027.

- Importe: 300 €.

- Importe pagado: 100 €.

- Pendiente: 200 €.

Fecha de evaluación:

10/03/2027.

Resultado:

- Cuota vencida.

- Importe vencido pendiente: 200 €.

- Días de atraso: 9 días.

## 10.3. Concepto de negocio: días de atraso

Los días de atraso indican cuánto tiempo lleva una obligación vencida sin satisfacerse completamente.

Para el MVP utilizaremos:

<img src="media/0hn8qpj3ld8-jsisa7scf.png" style="width:6.27083in;height:1.21875in" />

La diferencia se medirá en días naturales.

Una cuota completamente pagada no tendrá días de atraso actuales, aunque podrá conservarse su retraso histórico.

### Importancia

Los días de atraso permiten:

- Identificar operaciones con retrasos.

- Priorizar gestiones de cobro.

- Calcular indicadores de morosidad.

- Detectar posibles situaciones de riesgo.

## 10.4. RF-08.02. Consulta de préstamos impagados

El sistema permitirá consultar:

- Préstamos con cuotas vencidas.

- Número de cuotas vencidas.

- Importe vencido pendiente.

- Fecha del primer vencimiento impagado.

- Días de atraso de la deuda más antigua.

### Ejemplo

Un préstamo presenta:

| Cuota   | Vencimiento | Pendiente |
|---------|-------------|-----------|
| Enero   | 01/01/2027  | 300 €     |
| Febrero | 01/02/2027  | 150 €     |
| Marzo   | 01/03/2027  | 300 €     |

El sistema mostrará:

- Tres cuotas con deuda vencida.

- Importe vencido total: 750 €.

- Primer vencimiento impagado: 01/01/2027.

## 10.5. Concepto de negocio: morosidad frente a default

Conviene distinguir ambos conceptos.

**Morosidad:** existencia de obligaciones de pago vencidas y pendientes.

**Default o situación de incumplimiento:** clasificación que puede depender de criterios contractuales, internos o regulatorios.

No todos los retrasos generan automáticamente un default.

Por ejemplo, una cuota con cinco días de atraso puede considerarse impagada sin que necesariamente se cumplan los criterios de default regulatorio.

En LoanManager implementaremos inicialmente la detección de impagos.

La clasificación regulatoria quedará fuera del alcance de la primera versión.

## 10.6. RF-08.03. Regularización de impagos

Una regularización se produce cuando el cliente satisface las cantidades pendientes necesarias para resolver una situación de impago.

### Ejemplo

Un cliente tiene:

- Cuota vencida de enero: 300 €.

- Cuota vencida de febrero: 300 €.

Paga 600 €.

Si no existen otros conceptos exigibles y el pago se imputa íntegramente a esas cuotas:

- Enero queda pagada.

- Febrero queda pagada.

- Desaparece el importe vencido pendiente.

El préstamo deja de presentar impagos actuales.

Sin embargo, deberá conservarse el histórico de retrasos.

**Regla fundamental:** regularizar una deuda no significa borrar que anteriormente estuvo impagada.

## 10.7. RF-08.04. Proceso automático de detección

La aplicación ejecutará periódicamente un proceso que:

1.  Consulta las cuotas pendientes.

2.  Compara sus vencimientos con la fecha de evaluación.

3.  Identifica importes vencidos.

4.  Calcula días de atraso.

5.  Actualiza los indicadores de morosidad.

6.  Registra los cambios relevantes.

En tu arquitectura se había previsto utilizar inicialmente @Scheduled para esta funcionalidad.

El proceso deberá poder ejecutarse varias veces sin generar cambios duplicados.

# 11. RF-09. Estados del préstamo y finalización

**Prioridad: Alta**

## 11.1. Objetivo funcional

La aplicación deberá controlar el ciclo de vida de los préstamos e impedir transiciones inválidas.

## 11.2. Estados funcionales

| Estado               | Significado                                    |
|----------------------|------------------------------------------------|
| BORRADOR             | Solicitud en preparación                       |
| PENDIENTE_APROBACION | Solicitud enviada a revisión                   |
| APROBADO             | Financiación aprobada                          |
| RECHAZADO            | Solicitud denegada                             |
| ACTIVO               | Préstamo formalizado y desembolsado            |
| VENCIDO              | Préstamo que ha alcanzado su vencimiento final |
| IMPAGADO             | Préstamo con obligaciones vencidas pendientes  |
| CANCELADO            | Operación extinguida mediante una cancelación  |
| AMORTIZADO           | Préstamo completamente devuelto                |

Estos estados proceden del diseño de dominio establecido.

### Mejora recomendada

Para evitar ambigüedades, separaría:

**Estado contractual:**

- BORRADOR.

- PENDIENTE_APROBACION.

- APROBADO.

- RECHAZADO.

- ACTIVO.

- CANCELADO.

- AMORTIZADO.

**Situación de pago:**

- AL_DIA.

- CON_IMPAGOS.

**Indicador de vencimiento final:**

- NO_VENCIDO.

- VENCIDO.

¿Por qué?

Porque un préstamo puede estar activo y tener cuotas impagadas simultáneamente.

Un único campo de estado dificulta representar correctamente ambas situaciones.

## 11.3. RF-09.01. Cancelación anticipada total

La aplicación permitirá liquidar anticipadamente un préstamo.

Antes de hacerlo deberá comprobar:

- Capital pendiente.

- Intereses devengados exigibles.

- Comisiones aplicables, si existen.

- Otros importes pendientes.

### Ejemplo

Un préstamo tiene:

- Principal pendiente: 5.000 €.

- Intereses pendientes: 20 €.

- Comisión aplicable: 0 €.

Para liquidarlo, el cliente deberá satisfacer 5.020 €.

Una vez registrado correctamente el pago:

- Capital pendiente: 0 €.

- Intereses pendientes: 0 €.

- Deuda exigible pendiente: 0 €.

- Estado contractual: CANCELADO.

En este modelo, CANCELADO identificará la cancelación anticipada y AMORTIZADO la liquidación ordinaria al finalizar el calendario.

## 11.4. RF-09.02. Amortización ordinaria completa

Cuando el cliente haya satisfecho todas las obligaciones del préstamo, el sistema deberá marcarlo como AMORTIZADO.

No bastará con comprobar que el principal pendiente es cero.

También deberá verificarse que no quedan otros importes exigibles pendientes.

# 12. RF-10. Gestión de usuarios y permisos

**Prioridad: Alta para una versión multiusuario**

## 12.1. Objetivo funcional

La aplicación permitirá identificar a los usuarios y controlar qué operaciones pueden realizar.

Los roles definidos inicialmente son ADMIN, GESTOR y CONSULTA.

## 12.2. RF-10.01. Autenticación

El usuario deberá identificarse antes de acceder a información protegida.

La aplicación permitirá:

- Inicio de sesión.

- Cierre de sesión.

- Cambio de contraseña.

- Registro del último acceso.

- Bloqueo o desactivación de usuarios.

Inicialmente utilizaremos Spring Security con autenticación mediante JWT.

## 12.3. RF-10.02. Autorización

Los permisos iniciales serán:

| Funcionalidad       | CONSULTA | GESTOR | ADMIN |
|---------------------|----------|--------|-------|
| Consultar clientes  | Sí       | Sí     | Sí    |
| Crear clientes      | No       | Sí     | Sí    |
| Modificar clientes  | No       | Sí     | Sí    |
| Consultar préstamos | Sí       | Sí     | Sí    |
| Crear solicitudes   | No       | Sí     | Sí    |
| Aprobar préstamos   | No       | Sí     | Sí    |
| Registrar pagos     | No       | Sí     | Sí    |
| Consultar impagos   | Sí       | Sí     | Sí    |
| Gestionar usuarios  | No       | No     | Sí    |

### Regla de negocio

Un usuario con rol CONSULTA no podrá registrar pagos aunque intente llamar directamente a la API.

La autorización deberá verificarse en el backend, no solamente ocultando botones en React.

# 13. RF-11. Auditoría y trazabilidad

**Prioridad: Alta**

## 13.1. Objetivo funcional

La aplicación deberá conservar un histórico de las operaciones relevantes realizadas sobre los préstamos.

## 13.2. Concepto de negocio: trazabilidad

La trazabilidad permite reconstruir qué ocurrió con una operación.

Por ejemplo:

Un préstamo aparece cancelado.

El sistema debería permitir conocer:

- Quién lo canceló.

- Cuándo se canceló.

- Qué operación económica provocó la cancelación.

- Qué capital estaba pendiente.

- Qué importes se liquidaron.

## 13.3. RF-11.01. Registro de eventos

Se auditarán, entre otras:

- Alta de clientes.

- Modificación de datos.

- Creación de solicitudes.

- Aprobaciones y rechazos.

- Activaciones.

- Pagos.

- Amortizaciones anticipadas.

- Cancelaciones.

- Cambios de estado relevantes.

### Ejemplo

Un evento podría contener:

| Campo            | Valor                |
|------------------|----------------------|
| Operación        | APROBACION_PRESTAMO  |
| Préstamo         | PRESTAMO-000123      |
| Usuario          | gestor01             |
| Fecha            | 02/12/2026           |
| Estado anterior  | PENDIENTE_APROBACION |
| Estado posterior | APROBADO             |
| Resultado        | CORRECTO             |

## 13.4. RF-11.02. Consulta del histórico

Los usuarios autorizados podrán consultar la evolución de un préstamo.

La auditoría deberá ser resistente a modificaciones ordinarias y evitar almacenar contraseñas, tokens o información personal innecesaria.

# 14. RF-12. Consultas, indicadores y dashboard

**Prioridad: Media**

## 14.1. Objetivo funcional

La aplicación permitirá consultar información agregada sobre la cartera de préstamos.

Este módulo será especialmente útil cuando incorpores el frontend con React.

## 14.2. RF-12.01. Indicadores principales

El dashboard mostrará:

- Número de clientes activos.

- Número de préstamos activos.

- Capital total pendiente.

- Capital total concedido.

- Número de cuotas vencidas.

- Importe vencido pendiente.

- Préstamos con impagos.

- Pagos registrados en un periodo.

## 14.3. Concepto de negocio: cartera de préstamos

La cartera representa el conjunto de operaciones crediticias gestionadas.

Por ejemplo:

Una entidad tiene tres préstamos:

| Préstamo  | Capital pendiente |
|-----------|-------------------|
| P001      | 10.000 €          |
| P002      | 20.000 €          |
| P003      | 5.000 €           |
| **Total** | **35.000 €**      |

El capital pendiente agregado de la cartera es de 35.000 €.

## 14.4. Concepto de negocio: importe vencido

Es la suma de las obligaciones vencidas que todavía no se han satisfecho.

Ejemplo:

- Préstamo P001: 300 € vencidos.

- Préstamo P002: 500 € vencidos.

- Préstamo P003: sin deuda vencida.

Importe vencido agregado:

**800 €**

No debes confundir el importe vencido con todo el capital pendiente de esos préstamos.

## 14.5. RF-12.02. Filtros y búsquedas

El sistema permitirá filtrar préstamos por:

- Cliente.

- Estado.

- Fecha de formalización.

- Fecha de vencimiento.

- Capital concedido.

- Tipo de interés.

- Existencia de impagos.

Los listados deberán disponer de paginación y ordenación.

# 15. RF-13. Consulta de exposición crediticia

**Prioridad: Baja, evolución futura**

Este requisito es especialmente interesante porque en tu documentación ya habíamos previsto que LoanManager pudiera proporcionar información a Risk Exposure Hub.

## 15.1. Objetivo funcional

La aplicación permitirá consultar la exposición crediticia de un cliente derivada de sus préstamos.

## 15.2. Concepto de negocio: exposición crediticia

La exposición representa el importe de riesgo que mantiene una entidad frente a un cliente, según la definición utilizada.

Para el proyecto podemos comenzar con una definición simplificada:

**Exposición de principal = suma del principal pendiente de los préstamos activos del cliente.**

Ejemplo:

Juan tiene:

- Préstamo personal: 8.000 € pendientes.

- Préstamo de vehículo: 12.000 € pendientes.

Exposición de principal:

**20.000 €**

Este cálculo no constituye por sí solo una medida regulatoria completa de exposición.

## 15.3. RF-13.01. Consulta de exposición

La aplicación permitirá devolver:

- Cliente.

- Préstamos asociados.

- Capital pendiente por préstamo.

- Importe vencido por préstamo.

- Exposición total de principal.

- Fecha de cálculo.

Posteriormente, otra aplicación podrá consumir esta información mediante una API REST.

# 16. Reglas transversales que debes definir antes de programar

Aunque no todas constituyen requisitos funcionales independientes, son decisiones imprescindibles para que los cálculos y movimientos sean consistentes.

| Regla                                 | Decisión recomendada para LoanManager                         |
|---------------------------------------|---------------------------------------------------------------|
| Moneda                                | EUR inicialmente                                              |
| Tipo de interés                       | Fijo                                                          |
| Periodicidad                          | Mensual                                                       |
| Sistema de amortización               | Francés                                                       |
| Base de cálculo                       | TIN anual dividido entre 12 para periodos mensuales regulares |
| Precisión monetaria                   | Dos decimales                                                 |
| Redondeo                              | HALF_EVEN                                                     |
| Fecha de evaluación                   | Fecha de negocio configurable                                 |
| Pagos parciales                       | Permitidos                                                    |
| Orden de imputación inicial           | Intereses ordinarios y después principal                      |
| Pagos duplicados                      | Prohibidos mediante idempotencia                              |
| Pagos superiores a deuda exigible     | Rechazar o tratar como anticipo explícito                     |
| Capital pendiente negativo            | Prohibido                                                     |
| Modificación de préstamo activo       | Mediante operación controlada                                 |
| Eliminación de movimientos económicos | Prohibida                                                     |
| Corrección de pagos                   | Mediante reverso trazable                                     |
| Modificación de cuotas históricas     | Prohibida sin versionado                                      |

### Cuatro cuestiones especialmente importantes

**1. Fechas de vencimiento**

Debes decidir qué ocurre cuando una cuota vence el día 31 y el mes siguiente no tiene 31 días.

Recomiendo utilizar el último día válido del mes y conservar el día contractual de referencia.

**2. Días inhábiles**

Debes decidir si un vencimiento que cae en sábado, domingo o festivo se desplaza.

Para el MVP puedes mantener fechas naturales sin calendario bancario, documentando esa simplificación.

**3. Pagos con fecha anterior**

Si registras hoy un pago con fecha efectiva de hace diez días, puede ser necesario recalcular estados históricos.

Para la primera versión recomiendo utilizar la fecha de registro como fecha efectiva y dejar los pagos retroactivos para una fase posterior.

**4. Pagos concurrentes**

Dos usuarios podrían intentar pagar simultáneamente la misma cuota.

La aplicación debe evitar que ambos movimientos liquiden el mismo saldo.

Esto requiere transacciones y control de concurrencia, además de las validaciones funcionales.

# 17. Modelo funcional de datos

Para implementar los requisitos anteriores, necesitarás las siguientes entidades.

| Entidad              | Responsabilidad                               |
|----------------------|-----------------------------------------------|
| Cliente              | Identificación del titular                    |
| Prestamo             | Condiciones y situación de la financiación    |
| SolicitudPrestamo    | Datos y decisiones previas a la formalización |
| PlanAmortizacion     | Versión del calendario de devolución          |
| Cuota                | Obligación periódica de pago                  |
| Pago                 | Dinero recibido                               |
| AsignacionPago       | Aplicación del pago a una obligación          |
| MovimientoPrestamo   | Registro de movimientos económicos            |
| Usuario              | Persona autorizada a utilizar la aplicación   |
| Rol                  | Permisos asociados                            |
| EventoAuditoria      | Histórico de operaciones                      |
| RegistroIdempotencia | Prevención de operaciones duplicadas          |

Las entidades de clientes, préstamos, cuotas, pagos, asignaciones, usuarios y auditoría ya estaban contempladas en el modelo inicial. Propongo añadir explícitamente solicitud, plan versionado y movimientos para separar mejor el ciclo contractual del económico.

## Relaciones principales

- Un cliente puede tener varios préstamos.

- Un préstamo pertenece a un cliente en el modelo inicial.

- Un préstamo puede tener varios planes de amortización históricos.

- Un plan contiene varias cuotas.

- Un préstamo puede recibir múltiples pagos.

- Un pago puede distribuirse entre varias cuotas y conceptos.

- Una cuota puede recibir varios pagos parciales.

- Un usuario puede registrar múltiples operaciones auditadas.

Esta separación será fundamental cuando implementes los casos de uso en Spring Boot.

# 18. Requisitos de corrección de operaciones

Hay tres funcionalidades adicionales que considero necesarias para que el comportamiento económico sea sólido.

## RF-14. Reversión de pagos

Un gestor autorizado podrá revertir un pago registrado erróneamente.

Por ejemplo, se registra un pago de 500 € que realmente no se recibió.

El sistema deberá:

1.  Localizar el pago original.

2.  Comprobar que puede revertirse.

3.  Registrar un movimiento de reversión.

4.  Deshacer sus asignaciones económicas.

5.  Restaurar los importes pendientes correspondientes.

6.  Recalcular los estados afectados.

7.  Conservar el pago original y su reversión en el histórico.

No debe eliminarse directamente el registro del pago.

## RF-15. Consulta de movimientos

El usuario podrá consultar todos los movimientos económicos de un préstamo.

Por ejemplo:

- Desembolso inicial.

- Pago ordinario.

- Amortización anticipada.

- Reversión de pago.

- Liquidación final.

Cada movimiento deberá identificar su naturaleza, importe, fecha y operación de origen.

## RF-16. Consulta de deuda a una fecha

La aplicación permitirá consultar la posición económica de un préstamo en una fecha determinada.

Para una primera versión, bastará con consultar la posición actual y los movimientos históricos.

En una versión avanzada podrás reconstruir la deuda a una fecha pasada, teniendo en cuenta las reglas de devengo, pagos y valoraciones temporales.

Esta funcionalidad es especialmente útil para auditoría y reporting financiero.

# 19. Requisitos que dejaría fuera de la primera versión

Para que el proyecto sea manejable, no implementaría inicialmente:

| Funcionalidad                        | Motivo                                           |
|--------------------------------------|--------------------------------------------------|
| Tipos de interés variables           | Requieren índices de referencia y revisiones     |
| Cálculo contractual completo de TAE  | Requiere modelar gastos y flujos                 |
| Comisiones complejas                 | Añaden reglas contractuales                      |
| Intereses de demora                  | Requieren definir bases, fechas y límites        |
| Calendarios bancarios                | Requieren festivos y convenciones                |
| Préstamos multidivisa                | Introducen tipos de cambio                       |
| Garantías hipotecarias               | Amplían considerablemente el dominio             |
| Avales                               | Incorporan relaciones y obligaciones adicionales |
| Provisiones contables                | Requieren modelos contables y de riesgo          |
| Clasificación regulatoria de default | Requiere criterios normativos específicos        |
| Scoring crediticio                   | Requiere un modelo de decisión                   |
| Integración bancaria real            | Necesita sistemas externos                       |
| Refinanciaciones                     | Requieren modificaciones contractuales complejas |
| Condonaciones y quitas               | Requieren tratamiento económico específico       |

Todas estas funcionalidades pueden añadirse posteriormente sin convertirlas en dependencias del MVP.

# 20. Orden recomendado de implementación

Según el punto de partida que habíamos definido, primero debes conseguir que funcionen clientes, préstamos, simulación y cuotas, antes de introducir toda la infraestructura Cloud.

Mi recomendación es organizar el desarrollo de esta forma:

| Fase | Requisitos    | Resultado                              |
|------|---------------|----------------------------------------|
| 1    | RF-01         | Gestión completa de clientes           |
| 2    | RF-02         | Simulador financiero                   |
| 3    | RF-03         | Solicitudes de préstamo                |
| 4    | RF-04         | Aprobación, formalización y activación |
| 5    | RF-05         | Plan de amortización y cuotas          |
| 6    | RF-10         | Autenticación y permisos               |
| 7    | RF-06         | Pagos completos y parciales            |
| 8    | RF-08         | Detección y regularización de impagos  |
| 9    | RF-09         | Liquidación y estados finales          |
| 10   | RF-11 y RF-15 | Auditoría y movimientos                |
| 11   | RF-14         | Reversión de pagos                     |
| 12   | RF-07         | Amortización anticipada                |
| 13   | RF-12         | Dashboard                              |
| 14   | RF-16         | Consultas históricas                   |
| 15   | RF-13         | Exposición crediticia                  |

## Primer hito funcional

No necesitas construir todo lo anterior de una vez.

Tu primer objetivo debería ser conseguir este recorrido:

1.  Crear un cliente.

2.  Consultar sus datos.

3.  Simular un préstamo de 10.000 €.

4.  Generar correctamente las cuotas.

5.  Crear una solicitud.

6.  Aprobarla.

7.  Activar el préstamo.

8.  Guardar su plan de amortización.

9.  Consultar el capital pendiente.

Cuando este recorrido funcione correctamente, tendrás el núcleo de LoanManager.

Después podrás añadir pagos, impagos y el resto de operaciones.

# 21. Casos de prueba funcionales imprescindibles

Antes de considerar completado el proyecto, deberías comprobar al menos los siguientes escenarios.

| ID    | Escenario                               | Resultado esperado                      |
|-------|-----------------------------------------|-----------------------------------------|
| CP-01 | Crear cliente válido                    | Cliente creado                          |
| CP-02 | Crear cliente duplicado                 | Operación rechazada                     |
| CP-03 | Crear préstamo con capital negativo     | Operación rechazada                     |
| CP-04 | Simular préstamo sin intereses          | Cuotas calculadas correctamente         |
| CP-05 | Simular préstamo francés                | Plan coherente y capital final cero     |
| CP-06 | Activar préstamo no aprobado            | Operación rechazada                     |
| CP-07 | Registrar pago completo                 | Cuota liquidada                         |
| CP-08 | Registrar pago parcial                  | Deuda pendiente actualizada             |
| CP-09 | Repetir pago con misma clave            | No se duplica                           |
| CP-10 | Registrar pagos concurrentes            | No se sobreliquida la deuda             |
| CP-11 | Superar vencimiento sin pagar           | Cuota identificada como vencida         |
| CP-12 | Regularizar cuota vencida               | Desaparece el impago actual             |
| CP-13 | Amortizar anticipadamente               | Capital y plan recalculados             |
| CP-14 | Cancelar préstamo sin deuda             | Operación finalizada                    |
| CP-15 | Revertir pago                           | Saldos restaurados y reversión auditada |
| CP-16 | Consultar histórico                     | Movimientos conservados                 |
| CP-17 | Usuario CONSULTA intenta pagar          | Acceso denegado                         |
| CP-18 | Ejecutar dos veces detección de impagos | Sin duplicidades                        |
| CP-19 | Fallo durante registro de pago          | Transacción revertida                   |
| CP-20 | Modificar préstamo ya liquidado         | Operación rechazada                     |

# 22. Glosario de negocio para el desarrollo

Te recomiendo mantener este glosario en la documentación del proyecto.

| Concepto                | Definición                                                    |
|-------------------------|---------------------------------------------------------------|
| Cliente                 | Persona titular de una operación                              |
| Solicitud               | Petición de financiación                                      |
| Aprobación              | Decisión favorable sobre una solicitud                        |
| Formalización           | Establecimiento de condiciones contractuales definitivas      |
| Desembolso              | Entrega efectiva del dinero                                   |
| Principal               | Capital prestado                                              |
| Capital pendiente       | Principal todavía no devuelto                                 |
| Amortización            | Devolución de principal                                       |
| Cuota                   | Obligación periódica de pago                                  |
| Interés ordinario       | Coste financiero generado por el préstamo                     |
| TIN                     | Tipo de interés nominal                                       |
| TAE                     | Tasa anual equivalente                                        |
| Devengo                 | Generación de intereses por el transcurso del tiempo          |
| Vencimiento             | Fecha en la que debe satisfacerse una obligación              |
| Importe vencido         | Deuda cuyo vencimiento ya se ha producido                     |
| Impago                  | Obligación no satisfecha según lo previsto                    |
| Mora                    | Situación de retraso en el pago                               |
| Días de atraso          | Tiempo transcurrido desde un vencimiento impagado             |
| Regularización          | Resolución de una situación de deuda pendiente                |
| Amortización anticipada | Devolución de principal antes de lo previsto                  |
| Cancelación anticipada  | Liquidación total antes del vencimiento final                 |
| Imputación              | Distribución de un pago entre conceptos                       |
| Cartera                 | Conjunto de préstamos gestionados                             |
| Exposición              | Medida del riesgo económico frente a un titular               |
| Idempotencia            | Propiedad que evita duplicar efectos al repetir una operación |
| Reversión               | Operación que corrige los efectos de otra anterior            |
| Trazabilidad            | Capacidad de reconstruir el histórico de una operación        |

# 23. Recomendación final para tu proyecto

Alejandro, teniendo en cuenta que tu objetivo es mejorar como desarrollador Backend y posteriormente evolucionar hacia Cloud y DevOps, considero que **LoanManager debe ser primero una aplicación bancaria funcionalmente consistente y después una aplicación Cloud-Native**.

Lo más valioso del proyecto no será tener muchos endpoints, sino poder demostrar que sabes implementar reglas como:

- Calcular correctamente un préstamo.

- Distinguir capital, intereses y deuda.

- Generar planes de amortización.

- Procesar pagos parciales.

- Evitar operaciones duplicadas.

- Controlar impagos.

- Recalcular préstamos tras amortizaciones anticipadas.

- Mantener la integridad económica de las operaciones.

- Reconstruir el histórico financiero.

Además, estas funcionalidades encajan con la arquitectura modular en español que ya definimos para cliente, prestamo, cuota, pago e impago.

**Mi recomendación es utilizar esta especificación como documento funcional maestro**, pero implementar primero RF-01 y RF-02. Son los módulos que te permitirán validar la arquitectura y comenzar a trabajar con lógica financiera sin introducir demasiada complejidad.

He organizado los requisitos por procesos de negocio, incorporado ejemplos económicos y separado las reglas originales de las decisiones recomendadas. Así podrás utilizar cada apartado tanto para comprender el negocio como para diseñar tus entidades, casos de uso, validaciones y pruebas en Spring Boot.
